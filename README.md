# Job Platform - Microservices Practice

A deliberately small Spring Boot microservices project for practicing Dockerfiles, Docker Compose, container networking, environment variables, healthchecks, and service-to-service HTTP calls.

## Test the microservices

chmod +x test.sh
./test_endpoints.sh

## Services

| Service | Port | Database | Responsibility |
|---|---:|---|---|
| user-service | 8081 | userdb | Engineer/user profiles |
| company-service | 8082 | companydb | Company profiles |
| job-service | 8083 | jobdb | Job postings |
| application-service | 8084 | applicationdb | Applications; calls User and Job services over HTTP |

Each service is an independent Maven/Spring Boot application. No Dockerfile or Compose file is included intentionally: create them as the exercise.

## Requirements

- Java 21+
- Maven 3.9+
- PostgreSQL 16+
- Each service can run locally against its own database.

Default local DB settings are app / app123. Override with `DB_URL`, `DB_USER`, and `DB_PASSWORD`.
For container-to-container networking, set `DB_URL` to `jdbc:postgresql://<compose-service-name>:5432/<database>`.

## API examples

### 1. Create a user
`POST http://localhost:8081/api/users`
```json
{"fullName":"Mohamed Ali","email":"mohamed@example.com","title":"Junior DevOps Engineer"}
```

### 2. Create a company
`POST http://localhost:8082/api/companies`
```json
{"name":"Acme Tech","email":"hr@acme.example","website":"https://acme.example","description":"Cloud software company"}
```

### 3. Create a job
`POST http://localhost:8083/api/jobs`
```json
{"companyId":1,"title":"Junior Cloud Engineer","description":"Linux, Docker and AWS fundamentals","location":"Cairo","employmentType":"FULL_TIME"}
```

### 4. Apply for a job
`POST http://localhost:8084/api/applications`
```json
{"userId":1,"jobId":1}
```
Application Service calls User Service and Job Service to verify both IDs before saving the application. Configure:
- `USERS_SERVICE_URL` (default `http://localhost:8081`)
- `JOBS_SERVICE_URL` (default `http://localhost:8083`)

When running in Compose, these values must use the Compose service names, not `localhost`, e.g. `http://user-service:8081`.

### 5. Other endpoints

- `GET /api/users` and `GET /api/users/{id}`
- `GET /api/companies` and `GET /api/companies/{id}`
- `GET /api/jobs`, `GET /api/jobs/{id}`, optional `?companyId=1`
- `GET /api/applications`, optional `?userId=1` or `?jobId=1`
- `PATCH /api/applications/{id}/status?status=IN_REVIEW`

Allowed statuses: `SUBMITTED`, `IN_REVIEW`, `ACCEPTED`, `REJECTED`.

Every service exposes `GET /actuator/health`.

## Suggested Dockerization assignment

1. Write a multi-stage Dockerfile in each service folder (Maven build stage + JRE runtime stage).
2. Create one PostgreSQL container per service, with a named volume per database.
3. Create a `compose.yaml` with all 8 containers (4 apps + 4 databases).
4. Put all containers on a Compose network.
5. Set each app's `DB_URL` using the database service DNS name, e.g. `jdbc:postgresql://user-db:5432/userdb`.
6. Set `USERS_SERVICE_URL=http://user-service:8081` and `JOBS_SERVICE_URL=http://job-service:8083` for application-service.
7. Add `pg_isready` healthchecks to databases and make each app depend on its database health.
8. Test by creating a user, company, job, then applying to the job.

Important: `localhost` inside a container means that same container, not another service.
The project intentionally does not include Dockerfiles or Compose so you can practice creating them yourself.

## Notes / scope

- The services own separate databases. `job-service` stores `companyId` as an external reference; `application-service` stores `userId` and `jobId` as external references. Cross-service integrity is checked by HTTP calls where implemented.
