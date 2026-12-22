package com.squadyatra.user.controller;

import java.util.UUID;

import com.squadyatra.user.dto.Deactivation;
import com.squadyatra.user.dto.PageView;
import com.squadyatra.user.dto.ProfileUpdate;
import com.squadyatra.user.dto.StatusChange;
import com.squadyatra.user.dto.TypeChange;
import com.squadyatra.user.dto.UserSummary;
import com.squadyatra.user.dto.UserView;
import com.squadyatra.user.enums.AccountStatus;
import com.squadyatra.user.enums.UserType;
import com.squadyatra.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;
    public UserController(UserService users) {
        this.users = users;
    }

    @GetMapping("/me")
    public UserView me(@RequestHeader("X-User-Id") UUID userId) {
        return users.me(userId);
    }

    @PutMapping("/me")
    public UserView update(@RequestHeader("X-User-Id") UUID userId, @Valid @RequestBody ProfileUpdate request) {
        return users.update(userId, request);
    }

    @PostMapping("/me/deactivate")
    public UserView deactivate(@RequestHeader("X-User-Id") UUID userId, @Valid @RequestBody Deactivation request) {
        return users.deactivate(userId, request);
    }

    @GetMapping("/{id}")
    public UserView get(@RequestHeader("X-User-Id") UUID userId, @PathVariable UUID id) {
        return users.get(userId, id);
    }

    @GetMapping
    public PageView<UserSummary> list(@RequestHeader("X-User-Id") UUID userId,
            @RequestParam(required = false) AccountStatus status,
            @RequestParam(required = false) UserType type,
            @RequestParam(defaultValue = "0") int page, @RequestParam(defaultValue = "20") int size) {
        return users.list(userId, status, type, page, size);
    }

    @PutMapping("/{id}/status")
    public UserView status(@RequestHeader("X-User-Id") UUID userId, @PathVariable UUID id,
                           @Valid @RequestBody StatusChange request) {
        return users.status(userId, id, request);
    }

    @PutMapping("/{id}/type")
    public UserView type(@RequestHeader("X-User-Id") UUID userId, @PathVariable UUID id,
                         @Valid @RequestBody TypeChange request) {
        return users.type(userId, id, request);
    }

}