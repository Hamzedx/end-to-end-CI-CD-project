
# Job Platform Microservices

A containerized microservices job platform built with Spring Boot, PostgreSQL, Docker Compose, and an Nginx (`njs`) API Gateway.

## System Architecture

The system isolates each service with its own PostgreSQL instance and private Docker bridge network. Cross-service validation is enforced at the infrastructure and application layers without shared databases.

```mermaid
flowchart TD
    Client([Client / curl])

    subgraph Gateway Layer
        GW[API Gateway<br/>Nginx + njs :8080]
    end

    subgraph Application Layer
        US[user-service :8081]
        CS[company-service :8082]
        JS[job-service :8083]
        AS[application-service :8084]
    end

    subgraph Persistence Layer
        UDB[(user-db :5432)]
        CDB[(company-db :5432)]
        JDB[(job-db :5432)]
        ADB[(app-db :5432)]
    end

    Client -->|HTTP| GW
    Client -->|HTTP| US
    Client -->|HTTP| AS

    GW -->|Proxy /api/companies| CS
    GW -->|Validate & Proxy /api/jobs| JS

    AS -->|GET /api/users/id| US
    AS -->|GET /api/jobs/id| JS

    US ---|users-svc-net| UDB
    CS ---|company-svc-net| CDB
    JS ---|job-svc-net| JDB
    AS ---|app-svc-net| ADB

```

## Request Flows

### 1. Job Creation Validation (API Gateway)

Before forwarding a `POST /api/jobs` request to `job-service`, the Nginx `njs` module (`auth_company.js`) intercepts the payload, extracts `companyId`, and executes an internal subrequest to `company-service`.

```mermaid
sequenceDiagram
    actor Client
    participant GW as API Gateway (Nginx + njs)
    participant CS as company-service
    participant JS as job-service

    Client->>GW: POST /api/jobs {companyId, title, ...}
    GW->>GW: Parse JSON & extract companyId
    GW->>CS: Internal GET /api/companies/{companyId}
    alt Company Exists (200 OK)
        CS-->>GW: 200 OK
        GW->>JS: Forward POST /api/jobs
        JS-->>GW: 200 OK (Job Created)
        GW-->>Client: 200 OK
    else Company Not Found (404)
        CS-->>GW: 404 Not Found
        GW-->>Client: 400 Bad Request
    end

```

### 2. Job Application Verification (Service-to-Service)

When receiving `POST /api/applications`, `application-service` synchronously validates both `userId` and `jobId` via `RestClient` before persisting the record.

```mermaid
sequenceDiagram
    actor Client
    participant AS as application-service
    participant US as user-service
    participant JS as job-service
    participant DB as app-db

    Client->>AS: POST /api/applications {userId, jobId}
    AS->>US: GET /api/users/{userId}
    US-->>AS: 200 OK / 404 Not Found
    AS->>JS: GET /api/jobs/{jobId}
    JS-->>AS: 200 OK / 404 Not Found
    alt Both Exist
        AS->>DB: INSERT INTO job_applications
        DB-->>AS: Saved Record
        AS-->>Client: 200 OK
    else Invalid Reference
        AS-->>Client: 400 Bad Request
    end

```

## Services and Network Isolation

| Service | Container Port | Database | Docker Networks | Responsibility |
| --- | --- | --- | --- | --- |
| `api-gateway` | `8080` | None | `company-svc-net`, `job-svc-net` | Reverse proxy and `companyId` pre-check via `njs` |
| `user-service` | `8081` | `user-db` | `users-svc-net` | User profile management |
| `company-service` | `8082` | `company-db` | `company-svc-net` | Company profile management |
| `job-service` | `8083` | `job-db` | `job-svc-net` | Job posting management |
| `application-service` | `8084` | `app-db` | `app-svc-net`, `users-svc-net`, `job-svc-net` | Application tracking and user/job validation |

## Prerequisites

* Docker Engine 24+
* Docker Compose v2+

## Configuration

Create a `.env` file in the root directory alongside `docker-compose.yaml`:

```env
POST_USER=postgres
POST_PASSWORD=postgres

USER_DB_PORT=5431
COMPANY_DB_PORT=5432
JOB_DB_PORT=5433
APP_DB_PORT=5434

USER_SVC_PORT=8081
COMPANY_SVC_PORT=8082
JOB_SVC_PORT=8083
APP_SVC_PORT=8084
API_PORT=8080

```

## Deployment

Build the custom gateway image and start all services:

```bash
docker compose up -d --build

```

Verify container status:

```bash
docker compose ps

```

Stop and remove containers and volumes:

```bash
docker compose down -v

```

## Testing

Execute the automated integration test suite:

```bash
chmod +x test.sh
./test.sh

```

The test script verifies:

1. Actuator health endpoints across all four Spring Boot services.
2. Rejection of job creation with a non-existent `companyId` via `api-gateway`.
3. Company and job creation through `api-gateway`.
4. User creation through `user-service`.
5. Job application creation and cross-service validation in `application-service`.
6. Application status transitions (`SUBMITTED`, `IN_REVIEW`, `ACCEPTED`, `REJECTED`).
7. Rejection of applications referencing non-existent users or jobs.

## API Reference

### Gateway Endpoints (`:8080`)

* `POST /api/companies` — Body: `{"name": "string", "email": "string", "website": "string", "description": "string"}`
* `GET /api/companies` | `GET /api/companies/{id}`
* `POST /api/jobs` — Body: `{"companyId": 1, "title": "string", "description": "string", "location": "string", "employmentType": "FULL_TIME"}`
* `GET /api/jobs` | `GET /api/jobs/{id}` | `GET /api/jobs?companyId={id}`

### User Service (`:8081`)

* `POST /api/users` — Body: `{"fullName": "string", "email": "string", "title": "string"}`
* `GET /api/users` | `GET /api/users/{id}`

### Application Service (`:8084`)

* `POST /api/applications` — Body: `{"userId": 1, "jobId": 1}`
* `GET /api/applications` | `GET /api/applications?userId={id}` | `GET /api/applications?jobId={id}`
* `PATCH /api/applications/{id}/status?status={STATUS}`

```

```
