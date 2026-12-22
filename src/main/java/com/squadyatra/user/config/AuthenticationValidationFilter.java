package com.squadyatra.user.config;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@Order(Ordered.HIGHEST_PRECEDENCE)
public class AuthenticationValidationFilter extends OncePerRequestFilter {
    private final AuthValidationProperties properties;
    private final ObjectMapper mapper;
    private final HttpClient client = HttpClient.newHttpClient();

    public AuthenticationValidationFilter(AuthValidationProperties properties, ObjectMapper mapper) {
        this.properties = properties;
        this.mapper = mapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return request.getRequestURI().startsWith("/actuator/");
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain chain) throws ServletException, IOException {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Bearer access token required\"}");
            return;
        }
        try {
            HttpRequest validationRequest = HttpRequest.newBuilder(URI.create(properties.validationUrl()))
                    .header("Authorization", authorization)
                    .header("X-Required-Permissions",
                            method.equals("GET") ? "users:read" : "users:write")
                    .POST(HttpRequest.BodyPublishers.noBody())
                    .build();
            HttpResponse<String> validation = client.send(validationRequest,
                    HttpResponse.BodyHandlers.ofString());
            if (validation.statusCode() == 401) {
                response.setStatus(401);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Invalid or expired access token\"}");
                return;
            }
            if (validation.statusCode() != 200) {
                response.setStatus(503);
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Authentication service unavailable\"}");
                return;
            }
            Map<?, ?> result = mapper.readValue(validation.body(), Map.class);
            String subject = result.get("subject").toString();
            String role = result.get("role") == null ? "" : result.get("role").toString();
            Object permissionValue = result.get("permissions");
            List<?> permissions = permissionValue instanceof List<?> list ? list : List.of();

            String path = request.getRequestURI();
            String method = request.getMethod();
            if (method.equals("GET") && path.matches("/api/users/[^/]+")
                    && path.endsWith(subject) == false
                    && !"ADMIN".equalsIgnoreCase(role)) {
                response.setStatus(403);
                response.getWriter().write("{\"error\":\"Administrator access required\"}");
                return;
            }
            if ((method.equals("PUT") || method.equals("POST") || method.equals("DELETE")
                    || method.equals("PATCH")
                    || (method.equals("GET") && path.equals("/api/users")))
                    && !"ADMIN".equalsIgnoreCase(role)
                    && !permissions.contains("users:write")
                    && !permissions.contains("users:read")) {
                response.setStatus(403);
                response.getWriter().write("{\"error\":\"Insufficient permissions\"}");
                return;
            }
            HttpServletRequestWrapper wrapper = new HttpServletRequestWrapper(request) {
                @Override
                public String getHeader(String name) {
                    if ("X-User-Id".equalsIgnoreCase(name)) return subject;
                    if ("X-User-Role".equalsIgnoreCase(name)) return role;
                    return super.getHeader(name);
                }
            };
            chain.doFilter(wrapper, response);
        } catch (InterruptedException exception) {
            Thread.currentThread().interrupt();
            response.setStatus(503);
            response.getWriter().write("{\"error\":\"Authentication service unavailable\"}");
        } catch (Exception exception) {
            response.setStatus(503);
            response.getWriter().write("{\"error\":\"Authentication service unavailable\"}");
        }
    }
}
