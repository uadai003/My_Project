# Resource Allocation Management System

Java Spring Boot backend for managing shared resources, user allocation requests and administrative decisions. Data is persisted in MongoDB. JWT bearer authentication and role-based access control separate user and administrator operations.

## Technology stack

Java 17, Spring Boot 3.5.8, Spring Security, Spring Data MongoDB, Maven, Springdoc OpenAPI / Swagger UI, Docker and JUnit/Mockito.

## Local setup

Install Java 17 or compatible JDK, Maven and Git. Configure a MongoDB Atlas database with network access and a database user. From the project directory, set the following environment variables in PowerShell (replace placeholders locally):

```powershell
$env:MONGODB_URI = 'mongodb+srv://USERNAME:PASSWORD@HOST/resource_allocation?retryWrites=true&w=majority'
$env:JWT_SECRET = '<new-random-secret-at-least-32-bytes>'
$env:ADMIN_EMAIL = 'admin@example.com'
$env:ADMIN_PASSWORD = '<new-strong-password>'
$env:FRONTEND_ORIGIN = 'http://localhost:5173'
mvn clean package
java -jar target/resource-allocation-1.0.0.jar
```

Never commit actual credentials. URL-encode special characters in database passwords. Use a fresh deployment database or explicitly rotate existing account credentials. The `.env.example` file is a template, not automatically loaded by Spring Boot.

- Base URL: `http://localhost:8080`
- Swagger UI: http://localhost:8080/swagger-ui/index.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs
- Health check: http://localhost:8080/actuator/health
- Cloud URL: pending deployment.

## Authentication

Register a regular user, then log in using `/api/auth/login`. Administrators log in using their configured account. Copy the returned JWT access token (not the account ID). In Swagger UI, click **Authorize** and enter the token. For direct HTTP requests use:

```http
Authorization: Bearer <JWT_TOKEN>
Content-Type: application/json
```

## Implemented endpoints

All 15 operations from the exported Swagger API specification (v2.0). Role labels describe the intended access policy.

| Method | Endpoint | Purpose |
|---|---|---|
| `POST` | `/api/auth/register` | Register a user (Public) |
| `POST` | `/api/auth/login` | Authenticate an admin or user (Public) |
| `GET` | `/api/auth/me` | View current account (Authenticated) |
| `PUT` | `/api/admin/resources/{id}` | Update a resource (ADMIN) |
| `DELETE` | `/api/admin/resources/{id}` | Delete a resource (ADMIN) |
| `GET` | `/api/admin/resources` | List resources (ADMIN) |
| `POST` | `/api/admin/resources` | Create a resource (ADMIN) |
| `GET` | `/api/resources` | View available resources (USER) |
| `POST` | `/api/allocations` | Request resource allocation (USER) |
| `PATCH` | `/api/admin/allocations/{id}/release` | Release an allocation (ADMIN) |
| `PATCH` | `/api/admin/allocations/{id}/reject` | Reject a pending request (ADMIN) |
| `PATCH` | `/api/admin/allocations/{id}/approve` | Approve a pending request (ADMIN) |
| `GET` | `/api/allocations/my` | View own allocation history (USER) |
| `GET` | `/api/admin/allocations` | List allocation requests; optional status filter (ADMIN) |
| `GET` | `/api/admin/allocations/current` | View current allocations (ADMIN) |

For resource update/delete, `{id}` is the resource ID. For approve/reject/release, `{id}` is the allocation request ID. The optional `status` query parameter on `GET /api/admin/allocations` is a string; for example `?status=PENDING`.

## Request JSON examples

Examples are illustrative, not live credentials or IDs. Replace placeholders before sending requests.

### Register

```json
{
  "name": "Example Student",
  "email": "student@example.com",
  "password": "<your-new-password>"
}
```

Required fields: `email`, `name`, `password`.

- `name`: string (minLength: 0, maxLength: 120)
- `email`: string (minLength: 0, maxLength: 254, format: email)
- `password`: string (minLength: 8, maxLength: 72)

### Login

```json
{
  "email": "student@example.com",
  "password": "<your-password>"
}
```

Required fields: `email`, `password`.

- `email`: string (minLength: 0, maxLength: 254, format: email)
- `password`: string (minLength: 0, maxLength: 72)

### Create

```json
{
  "name": "Laptop",
  "description": "Laptop for project work"
}
```

Required fields: `description`, `name`.

- `name`: string (minLength: 0, maxLength: 120)
- `description`: string (minLength: 0, maxLength: 1000)

### Update

```json
{
  "name": "Laptop",
  "description": "Updated description",
  "active": true
}
```

Required fields: `active`, `description`, `name`.

- `name`: string (minLength: 0, maxLength: 120)
- `description`: string (minLength: 0, maxLength: 1000)
- `active`: boolean

### Request

```json
{
  "resourceId": "<resource-id>"
}
```

Required fields: `resourceId`.

- `resourceId`: string (minLength: 1)

### Decision

```json
{
  "reason": "Request reviewed"
}
```

Required fields: none.

- `reason`: string (minLength: 0, maxLength: 1000)

## Response schemas

### ResourceView

| Field | Type |
|---|---|
| `id` | string |
| `name` | string |
| `description` | string |
| `active` | boolean |
| `available` | boolean |

### AllocationView

| Field | Type |
|---|---|
| `id` | string |
| `userId` | string |
| `resourceId` | string |
| `status` | string |
| `createdAt` | string (date-time) |
| `decidedAt` | string (date-time) |
| `reason` | string |

Resource and allocation list endpoints return arrays of their corresponding view objects. Authentication endpoints return JSON objects; their exact fields are not specified in the OpenAPI schema. DELETE returns 204 with no response body.

## HTTP status codes

| Code | Meaning |
|---|---|
| 200 | Successful retrieval or update |
| 201 | Created |
| 204 | Successful deletion, no content |
| 400 | Invalid request (general expected error) |
| 401 | Missing or invalid authentication |
| 403 | Insufficient permissions |
| 404 | Resource not found (general expected error) |
| 409 | Conflict, such as an unavailable resource or already decided request |

The Swagger export documents success responses only. Error codes above are general API guidance; 401, 403 and 409 were observed during local testing.

## Evaluation workflow

1. Log in as admin and create a resource.
2. Register and log in as a user, then list available resources.
3. Submit an allocation request using a resource ID.
4. Log in as admin, list pending requests and approve or reject using the allocation ID.
5. Log in as the user and inspect `/api/allocations/my`.
6. Verify that another user cannot request an already allocated resource and cannot access admin endpoints.
7. As admin, inspect current allocations and exercise release, update and delete operations.

Business rules: one user per resource at a time; allocation decisions are managed by administrators; users view their own allocation history. Sequential duplicate allocation prevention was tested locally; concurrent allocation behavior has not been independently verified.

## Build and test

```powershell
mvn clean test
mvn clean package
```

Local build reported 25 Java source files compiled and 2 tests passed with zero failures or errors. Local Swagger testing covered registration, login, resource creation/listing, request submission, approval/rejection, duplicate allocation prevention and role restrictions. Cloud deployment and the remaining endpoint tests are not yet verified.

## Deployment

The included Dockerfile builds the application with Maven and runs the packaged JAR on Java 17. For Render deployment from `My_Project`, use Docker runtime, branch `main`, root directory `resource-allocation-springboot`, and configure the environment variables securely in the dashboard. Set `FRONTEND_ORIGIN` to the actual frontend origin when applicable. The application uses `PORT` with default 8080.

## Repository

Evaluation repository: https://github.com/uadai003/My_Project

Project folder: `resource-allocation-springboot/`
