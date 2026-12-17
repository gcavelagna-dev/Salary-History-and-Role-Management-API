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
- Database connection URL, username, and password (`DB_URL`, `DB_USERNAME`, `DB_PASSWORD`)
- Mail / SMTP settings (`MAIL_HOST`, `MAIL_PORT` — defaults to local Mailpit at `localhost:1025`)

## Running the Application
1. Ensure PostgreSQL is reachable and environment properties are configured.
2. Start the Spring Boot application with `mvn spring-boot:run` (requires Maven installed) or directly from your IDE.
3. Access Swagger UI at `http://localhost:8080/swagger-ui/index.html#/` (when running on port `8080`).

## Running Tests
```bash
mvn test
