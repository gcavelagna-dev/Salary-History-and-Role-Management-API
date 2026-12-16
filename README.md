# Salary History and Role Management API

REST API built with Java and Spring Boot to manage users, job roles, salary raises, and immutable wage history records.

## Tech Stack
- Java & Spring Boot
- Spring Data JPA & PostgreSQL (Supabase)
- Spring Mail (`JavaMailSender`) & Mailpit (local SMTP testing)
- Springdoc OpenAPI / Swagger UI
- JUnit 5 & Mockito

## Configuration
Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties` (or configure environment variables) before running the application:
- Database connection URL, username, and password
- Mail / SMTP settings (`spring.mail.host`, `spring.mail.port`, etc.)

## Running the Application
1. Ensure PostgreSQL is reachable and environment properties are configured.
2. Start the Spring Boot application (`./mvnw spring-boot:run` or via your IDE).
3. Access Swagger UI at `http://localhost:8080/swagger-ui/index.html#/` (when running on port `8080`).

## Main Endpoints
- `GET /api/users` — Paginated list with optional search
- `GET /api/users/{id}` — Get user by ID
- `GET /api/users/grouped-by-role` — Users grouped by `JobRole`
- `POST /api/users` — Create user
- `PUT /api/users/{id}` — Update user
- `DELETE /api/users/{id}` — Delete user
- `PUT /api/users/{id}/wage-raise` — Apply percentage raise and record `WageHistory`
- `PATCH /api/users/{id}/job-role` — Update user's job role
