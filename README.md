# DevConnect — Lab 01 (Group B)

Spring Boot REST API for **DevConnect** (Developer & Project modules) backed by PostgreSQL and Spring Data JPA, using DTOs at the API boundary.

- **Group**: Group B
- **Repository**: https://github.com/Dhinakarg/SpringBoot

---

## Setup & Database Instructions

### Prerequisites
- **Java 17+** (tested with Java 26)
- **PostgreSQL** running on `localhost:5432`

### 1. Create the Database
```sql
CREATE DATABASE devconnect;
```

### 2. Configure Database Password
Create a `.env` file in the project root (gitignored) or set the `DB_PASSWORD` environment variable:
```properties
DB_PASSWORD=your_postgres_password
```
`src/main/resources/application.properties` imports `.env` automatically via `spring.config.import=optional:file:.env[.properties]`. Hibernate (`ddl-auto=update`) creates/updates tables on startup.

### 3. Run the Application & Tests
```powershell
# Run tests
.\mvnw.cmd clean test

# Start the server (http://localhost:8080)
.\mvnw.cmd spring-boot:run
```

---

## API Endpoints

### Health
| Method | Path | Description | Status Codes |
| :--- | :--- | :--- | :--- |
| `GET` | `/health` | Health check | `200 OK` |
| `GET` | `/api/v1/status` | Service status & timestamp | `200 OK` |

### Developers (`/api/v1/developers`)
| Method | Path | Request DTO | Response DTO | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/developers` | `CreateDeveloperRequest` | `DeveloperResponse` | `201 Created`, `400 Bad Request`, `409 Conflict` |
| `GET` | `/api/v1/developers` | — | `List<DeveloperResponse>` | `200 OK` |
| `GET` | `/api/v1/developers/{id}` | — | `DeveloperResponse` | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/developers/{id}` | `ReplaceDeveloperRequest` | `DeveloperResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/developers/{id}` | `UpdateDeveloperRequest` | `DeveloperResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/developers/search?skill=` | — | `List<DeveloperResponse>` | `200 OK` |

### Projects (`/api/v1/projects`)
| Method | Path | Request DTO | Response DTO | Status Codes |
| :--- | :--- | :--- | :--- | :--- |
| `POST` | `/api/v1/projects` | `CreateProjectRequest` | `ProjectResponse` | `201 Created`, `400 Bad Request`, `404 Not Found` (invalid `ownerId`), `409 Conflict` |
| `GET` | `/api/v1/projects` | — | `List<ProjectResponse>` | `200 OK` |
| `GET` | `/api/v1/projects/{id}` | — | `ProjectResponse` | `200 OK`, `404 Not Found` |
| `PUT` | `/api/v1/projects/{id}` | `ReplaceProjectRequest` | `ProjectResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `PATCH` | `/api/v1/projects/{id}` | `UpdateProjectRequest` | `ProjectResponse` | `200 OK`, `400 Bad Request`, `404 Not Found`, `409 Conflict` |
| `GET` | `/api/v1/projects/search?skill=` | — | `List<ProjectResponse>` | `200 OK` |
| `GET` | `/api/v1/projects/developers/{id}` | — | `List<ProjectResponse>` | `200 OK` |
| `DELETE` | `/api/v1/projects/{id}` | — | — | `204 No Content`, `404 Not Found` |

---

## Request / Response DTO Descriptions

### Developer DTOs (`dto/developer/`)
- **`CreateDeveloperRequest` (`POST`) / `ReplaceDeveloperRequest` (`PUT`)**:
  - `name` *(String, required, 2–100 chars)*
  - `email` *(String, required, valid email)*
  - `phoneNumber` *(String, required, 7–15 digits/symbols)*
  - `bio` *(String, optional, max 2000 chars)*
  - `city` *(String, optional)*
  - `linkedInURL` *(String, optional, max 255 chars)*
  - `gitHubURL` *(String, optional, max 255 chars)*
  - `yearsOfExperience` *(Double, optional, 0–60)*
  - `skills` *(List\<String\>, optional — resolved/created in `skills` table)*
- **`UpdateDeveloperRequest` (`PATCH`)**:
  - Same fields, all optional. Omitted fields and explicit `null` values leave existing stored values unchanged; non-null values are validated.
- **`DeveloperResponse`**:
  - Server-controlled: `id`, `createdAt`, `updatedAt`, plus `name`, `email`, `phoneNumber`, `bio`, `city`, `linkedInURL`, `gitHubURL`, `yearsOfExperience`, and `skills` (`List<String>`).

### Project DTOs (`dto/project/`)
- **`CreateProjectRequest` (`POST`) / `ReplaceProjectRequest` (`PUT`)**:
  - `projectTitle` *(String, required, 2–150 chars)*
  - `description` *(String, optional, max 2000 chars)*
  - `skills` *(List\<String\>, optional)*
  - `ownerId` *(Long, optional — resolved against `DeveloperRepository`)*
  - `githubUrl` *(String, optional, unique)*
  - `status` *(`ProjectStatus`: `OPEN`, `IN_PROGRESS`, `COMPLETED`, `CANCELLED` — defaults to `OPEN`)*
- **`UpdateProjectRequest` (`PATCH`)**:
  - Same fields, all optional. Omitted fields and explicit `null` values leave existing stored values unchanged.
- **`ProjectResponse`**:
  - Server-controlled: `projectId`, `createdAt`, `updatedAt`, plus `projectTitle`, `description`, `skills`, `ownerId`, `ownerName`, `githubUrl`, `status`, and `memberIds` (`List<Long>`).

---

## Verification & Postman Collection

- **Postman Collection**: Import [`DevConnect_Lab01.postman_collection.json`](DevConnect_Lab01.postman_collection.json) to test all Developer and Project endpoints.
- **Automated Tests**: `.\mvnw.cmd clean test` passed (`4` tests: `DevConnectApplicationTests.contextLoads` + 3 tests in `DeveloperDtoTests` covering Bean Validation and `DeveloperResponse.fromEntity`).
- **Live End-to-End Checks Performed**:
  - Created, retrieved, listed, full-updated (`PUT`), and partial-updated (`PATCH`) both Developer and Project records; confirmed untouched fields remained unchanged on `PATCH`.
  - Verified case-insensitive skill searches (matching & non-matching), `GET /api/v1/projects/developers/{id}`, `404 Not Found` on unknown IDs, and `409 Conflict` on duplicate email/phone/`githubUrl`.
  - Restarted the Spring Boot process and verified records persisted in PostgreSQL with DTO-shaped JSON responses (no recursive entity graphs).

---

## Incomplete / Out-of-Scope Work
- Global `@RestControllerAdvice` exception handler and custom domain exception classes (out of Lab 01 scope; validation/conflict statuses are handled via `@Valid` and `ResponseStatusException`).
- Dedicated `ProjectMember` management endpoints (add/remove members), Flyway migrations, pagination, and authentication (scheduled for later labs).
