# SquadYatra User Service

Java 21 / Spring Boot 4 service for private SquadYatra user profiles and account
lifecycle data.

## Responsibilities

- Read and update private profiles
- Account status and user-type administration
- Profile ownership and admin checks
- Database-backed audit and optimistic versioning
- Deactivation and profile lifecycle operations

Authentication has moved to `squadyatra-auth`. This service does not issue tokens,
store passwords or accept registration and password-reset requests.
On every API request, it calls `POST /api/auth/validate` and derives the verified user
identity and role from the authentication response.
Its stable account identifier is the same UUID stored as `auth_accounts.id`.

## API

All client traffic goes through `squadyatra-gateway`.

| Method | Gateway path | Access |
|---|---|---|
| GET | `/api/users/me` | Valid token |
| PUT | `/api/users/me` | `users:write` |
| POST | `/api/users/me/deactivate` | `users:write` |
| GET | `/api/users/{uuid}` | `users:read`; owner or admin |
| GET | `/api/users` | `users:read`; admin |
| PUT | `/api/users/{uuid}/status` | `users:write`; admin |
| PUT | `/api/users/{uuid}/type` | `users:write`; admin |

Authentication endpoints are:

| Method | Gateway path |
|---|---|
| POST | `/api/auth/register` |
| POST | `/api/auth/login` |
| POST | `/api/auth/refresh` |
| POST | `/api/auth/logout` |
| POST | `/api/auth/password-reset/request` |
| POST | `/api/auth/password-reset/confirm` |
| POST | `/api/auth/email/verify/request` |
| POST | `/api/auth/email/verify/confirm` |

## Database

Schema ownership is centralized in
[squadyatra-database](https://github.com/squadyatra/squadyatra-database).
The user service owns application operations on `users` and `user_audit`.
The authentication service owns `auth_accounts`, `auth_refresh_tokens`,
`auth_security_tokens`, and `auth_audit`.

Application deployments must use `hibernate.ddl-auto=validate` and require database
migrations to run before application startup.

## Local development

```powershell
$env:JAVA_HOME="C:\Program Files\Java\jdk-21"
$env:Path="$env:JAVA_HOME\bin;$env:Path"
.\mvnw.cmd clean verify
.\mvnw.cmd spring-boot:run
```

The service listens on port `8081`.
