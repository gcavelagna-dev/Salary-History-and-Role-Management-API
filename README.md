# Salary History and Role Management API

A REST API for managing employees, job roles, salary adjustments, and salary history. Built as a software development study project, it demonstrates how a Java backend can enforce business rules, persist data, and provide services to a separate web application.

> **Local-only project:** the API and its companion front-end are functional when run locally, but are not deployed and have no public demo environment.

## Full-Stack Project

This API powers the **Salary History Dashboard**, a React application for managing employee records and salary changes.

**Front-end repository:** [Front-End-API-Salary-History](https://github.com/gcavelagna-dev/Front-End-API-Salary-History)

The front-end handles the user interface and sends HTTP requests to this API. This API owns validation, business rules, database persistence, salary calculations, and salary-raise email notifications.

```text
Browser
   |
   v
React + Vite front-end (localhost:5173)
   |  HTTP/JSON
   v
Spring Boot REST API (localhost:8080/api)
   |                 |
   v                 v
PostgreSQL       SMTP / Mailpit
```

Both projects must be started locally to use the complete application. See the [front-end README](https://github.com/gcavelagna-dev/Front-End-API-Salary-History#salary-history-dashboard) for its setup instructions.

## Features

- Create, retrieve, search, paginate, update, and delete employee records.
- Group employees by their current job role.
- Change an employee's job role independently of their salary.
- Apply percentage-based salary raises and record each adjustment in salary history.
- Send an email notification when a salary raise is applied.
- Validate request data, normalize email addresses, and prevent duplicate employee emails.
- Explore and try the API through the generated Swagger UI.

## Technology

- Java 17
- Spring Boot 3.4.5, Spring Web, Spring Data JPA, and Bean Validation
- PostgreSQL
- Spring Mail (`JavaMailSender`); Mailpit can be used for local SMTP testing
- Springdoc OpenAPI / Swagger UI
- JUnit 5 and Mockito
- Maven

## Requirements

- Java 17 or later
- Maven
- PostgreSQL, local or hosted
- The companion [front-end project](https://github.com/gcavelagna-dev/Front-End-API-Salary-History) to run the full-stack application
- Mailpit or another SMTP server if you want to receive and inspect salary-raise email notifications locally

## Run Locally

### 1. Clone the API

```bash
git clone https://github.com/gcavelagna-dev/Salary-History-and-Role-Management-API.git
cd Salary-History-and-Role-Management-API
```

### 2. Configure the database and email

Copy `src/main/resources/application.properties.example` to `src/main/resources/application.properties`, then set the database connection details. The example uses these environment variables:

| Variable | Purpose | Example default |
| --- | --- | --- |
| `DB_URL` | PostgreSQL JDBC connection URL | `jdbc:postgresql://localhost:5432/your-db` |
| `DB_USERNAME` | Database username | `changeme` |
| `DB_PASSWORD` | Database password | `changeme` |
| `MAIL_HOST` | SMTP server host | `localhost` |
| `MAIL_PORT` | SMTP server port | `1025` |

Set the database values to match your PostgreSQL instance; the example credentials are placeholders. The default SMTP settings target a local Mailpit instance. Email delivery is best-effort: a notification failure is logged and does not undo a successfully recorded salary raise.

### 3. Start the API

Start the application from your IDE, or run it with Maven:

```bash
mvn spring-boot:run
```

By default, the API is available at `http://localhost:8080/api`. The API uses the configured database and creates or updates its schema through Hibernate.

### 4. Start the front-end

Clone the [front-end repository](https://github.com/gcavelagna-dev/Front-End-API-Salary-History), install its dependencies, and configure its API URL as described in its README. The default URL is `http://localhost:8080/api`.

Run the front-end from its project folder:

```bash
npm run dev
```

On Windows, if `npm` is not available as a terminal command, use:

```powershell
npm.cmd run dev
```

Vite serves the dashboard at `http://localhost:5173`. Keep the API, database, front-end, and (if testing email) SMTP server running while using the application.

## API Reference

Swagger UI is available at [`http://localhost:8080/swagger-ui/index.html`](http://localhost:8080/swagger-ui/index.html) while the API is running.

All routes below are prefixed with `/api`.

| Method | Endpoint | Description |
| --- | --- | --- |
| `POST` | `/users` | Create an employee |
| `GET` | `/users?page=0&size=10&search={term}` | Search and paginate employees |
| `GET` | `/users/{id}` | Retrieve an employee by ID |
| `GET` | `/users/grouped-by-role` | Retrieve employees grouped by job role |
| `GET` | `/users/{id}/wage-history?page=0&size=10` | Retrieve paginated salary history, newest first |
| `PUT` | `/users/{id}` | Update an employee's details |
| `PUT` | `/users/{id}/wage-raise` | Apply a percentage raise and record its history |
| `PATCH` | `/users/{id}/job-role` | Change an employee's job role without changing salary |
| `DELETE` | `/users/{id}` | Delete an employee |

The default employee-list page size is 10. Search matches employee names or email addresses. Job roles are represented by the API's `JobRole` enum values, such as `JUNIOR_BACKEND_DEVELOPER`; keep the front-end's selectable values aligned with that enum.

Example request to apply a raise:

```http
PUT /api/users/1/wage-raise
Content-Type: application/json

{
  "percentage": 15.00,
  "reason": "Promotion to Mid-Level Back-End Developer",
  "appliedBy": "Tech Lead"
}
```

Each successful raise updates the employee's salary and creates a history record containing the previous salary, new salary, percentage, reason, and person who applied it.

## Tests

Run the automated test suite with Maven:

```bash
mvn test
```

## Project Scope

This repository is a personal study project focused on REST API design, Java/Spring development, validation, persistence, and communication between a front-end and back-end. The application is intended to run locally and is not configured as a public production service.
