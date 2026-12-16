# Resource Allocation Management System — FSD-01
Java 17 / Spring Boot 3.5 / Spring Security / JWT HS256 / Spring Data MongoDB / MongoDB Atlas / Maven. Backend only. No JavaScript runtime.

## Local setup (Windows PowerShell)
Create a MongoDB Atlas cluster, a database user with readWrite access to resource_allocation (and permission to create indexes), and allow your current public IP in Network Access. Use the Drivers connection string, with the database name after the host and URL-encoded password. Atlas supports replica-set transactions; standalone MongoDB does not.
```powershell
$env:MONGODB_URI='mongodb+srv://USERNAME:PASSWORD@HOST/resource_allocation?retryWrites=true&w=majority'
$env:ADMIN_EMAIL='admin@example.com'
$env:ADMIN_PASSWORD='YOUR_STRONG_ADMIN_PASSWORD'
$env:JWT_SECRET=[guid]::NewGuid().ToString('N')+[guid]::NewGuid().ToString('N')
mvn clean test
mvn spring-boot:run
```
Keep credentials private. Admin is seeded on startup; changing the environment password does not reset an existing account. Collections and indexes are created automatically. Check http://localhost:8080/actuator/health.

## Permissions and endpoints
All endpoints except registration, login and operational health require Authorization: Bearer TOKEN. Registration always creates USER; ADMIN is provisioned from environment. Login returns token and user role for future UI routing. Tokens expire after one hour.

| Method | Path | Role | JSON body |
|---|---|---|---|
| POST | /api/auth/register | Public | {"name":"Student","email":"student@example.com","password":"StudentPass123"} |
| POST | /api/auth/login | Public | {"email":"student@example.com","password":"StudentPass123"} |
| GET | /api/auth/me | Both | — |
| GET | /api/resources | Both | — |
| GET | /api/admin/resources | ADMIN | — |
| POST | /api/admin/resources | ADMIN | {"name":"Laptop","description":"Lab laptop"} |
| PUT | /api/admin/resources/{id} | ADMIN | {"name":"Laptop","description":"Updated","active":true} |
| DELETE | /api/admin/resources/{id} | ADMIN | — (soft deactivate) |
| POST | /api/allocations | USER | {"resourceId":"RESOURCE_ID"} |
| GET | /api/allocations/my | USER | — |
| GET | /api/admin/allocations | ADMIN | — (optional ?status=PENDING) |
| GET | /api/admin/allocations/current | ADMIN | — |
| PATCH | /api/admin/allocations/{id}/approve | ADMIN | {"reason":"Approved"} |
| PATCH | /api/admin/allocations/{id}/reject | ADMIN | {"reason":"Unavailable"} |
| PATCH | /api/admin/allocations/{id}/release | ADMIN | {"reason":"Returned"} |

## Database collections
accounts (_id, name, email, password BCrypt hash, role); resources (_id, name, description, active, revision); allocations (_id, userId, resourceId, status, createdAt, decidedAt, reason). IDs are strings in API responses. Partial unique indexes enforce one approved allocation per resource and one pending request per user/resource. Transactions update the resource revision before changing allocations, forcing concurrent writers to conflict. Retry a request after a transient conflict. Approving rejects competing pending requests. Release and soft deactivation retain history.

## Render deployment
Push to GitHub without secrets. Create a Render Web Service using Docker runtime. Set MONGODB_URI, JWT_SECRET, ADMIN_EMAIL, ADMIN_PASSWORD and optionally FRONTEND_ORIGIN. Allow Render outbound IP addresses in Atlas Network Access. Set health check to /actuator/health. Deploy and copy the actual service URL. No PostgreSQL service needed.

Live backend URL: pending deployment. Frontend: excluded by request; full assignment requires frontend and UI role checks.

## Verification
Import `postman_collection.json` and run in order against a fresh database or change the test emails for subsequent runs. Collection checks authentication, role restrictions, competing requests, approval, rejection, release and availability. Also restart service and verify records remain. Build and integration tests have not been executed in the authoring environment; run them before submission.

## Version 3
MongoDB edition. Swagger: http://localhost:8080/swagger-ui/index.html. Docker Compose uses an external Atlas database: copy .env.example to .env, set credentials, then docker compose up --build. No local MongoDB server required.
