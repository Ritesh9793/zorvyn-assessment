# Finance Data Processing and Access Control Backend

Spring Boot backend for a finance dashboard assessment. The project demonstrates:

- user management with roles and active or inactive status
- finance record CRUD with validation and filtering
- dashboard summary APIs for totals, trends, and recent activity
- backend-enforced role-based access control
- error handling with consistent API responses

## Tech stack

- Java 17+
- Spring Boot 4
- Spring Web
- Spring Security
- Spring Data JPA
- H2 in-memory database

## Role model

- `VIEWER`: can access dashboard summaries only
- `ANALYST`: can read finance records and dashboard summaries
- `ADMIN`: can manage users and perform full finance record CRUD

## Default users

- `admin / admin123`
- `analyst / analyst123`
- `viewer / viewer123`
- `inactive / inactive123`

The inactive user exists to demonstrate access control around user status.

## Running the project

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8080`.

## Authentication

This project supports both HTTP Basic authentication and bearer token authentication.

Send credentials with each request. Basic auth example:

```bash
curl -u admin:admin123 http://localhost:8080/api/dashboard/summary
```

Bearer token login example:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

Then send:

```bash
Authorization: Bearer <accessToken>
```

## Swagger and Postman

- Swagger UI: `http://localhost:8080/swagger-ui.html`
- OpenAPI JSON: `http://localhost:8080/v3/api-docs`
- OpenAPI YAML: `http://localhost:8080/v3/api-docs.yaml`
- Postman collection: `postman/finance-dashboard.postman_collection.json`

## API overview

### Users

- `POST /api/auth/login`
- `POST /api/users`
- `GET /api/users`
- `GET /api/users/{id}`
- `PUT /api/users/{id}`
- `DELETE /api/users/{id}`

Admin only.

### Finance records

- `POST /api/records`
- `GET /api/records`
- `GET /api/records/{id}`
- `PUT /api/records/{id}`
- `DELETE /api/records/{id}`

Filtering is supported on `GET /api/records` using:

- `startDate`
- `endDate`
- `category`
- `type`
- `page`
- `size`

### Dashboard

- `GET /api/dashboard/summary`

Accessible to all active authenticated roles.

## Example requests

Create a user:

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "username": "manager",
    "password": "manager123",
    "fullName": "Finance Manager",
    "role": "ANALYST",
    "status": "ACTIVE"
  }'
```

Create a finance record:

```bash
curl -u admin:admin123 -X POST http://localhost:8080/api/records \
  -H "Content-Type: application/json" \
  -d '{
    "amount": 1500.00,
    "type": "INCOME",
    "category": "Bonus",
    "recordDate": "2026-04-01",
    "notes": "Quarterly performance bonus"
  }'
```

Filter expense records:

```bash
curl -u analyst:analyst123 "http://localhost:8080/api/records?type=EXPENSE&category=Rent"
```

Get dashboard summary:

```bash
curl -u viewer:viewer123 http://localhost:8080/api/dashboard/summary
```

## Design notes

- User credentials are stored in the database with BCrypt-hashed passwords.
- Bearer token login is backed by an in-memory token store with expiry to keep the implementation simple for assessment.
- Finance records store the creator so audit context is preserved.
- Users now include both `createdAt` and `updatedAt` timestamps for lightweight auditability.
- Validation is implemented at the request DTO level.
- Errors return structured JSON with status, message, path, and details.
- Seed data is loaded automatically on startup for easier evaluation.

## Assumptions and Tradeoffs

- H2 is used to keep setup fast and reproducible for evaluation. In production this would likely be PostgreSQL or MySQL.
- The token authentication flow uses short-lived in-memory bearer tokens instead of a full OAuth2 or JWT stack. This keeps the code easier to review while still demonstrating token-based access.
- HTTP Basic auth is kept alongside bearer tokens so evaluators can test quickly without a separate login step.
- Record listing pagination is intentionally lightweight and query-parameter based to keep the API straightforward.
- Audit support is limited to timestamps. A production system would usually also track who updated each resource.

## Tests

Run:

```bash
mvn test
```

Included tests verify:

- viewer access to dashboard summary
- analyst restriction on record creation
- admin ability to create finance records
- validation failures for invalid input
- forbidden access to user management for viewer role
- paginated finance record listing
- bearer token login and authorized access
- audit timestamp updates for users

## Owner / Auther

- Ritesh Gupta
- ritesh97935gupt@gmail.com
