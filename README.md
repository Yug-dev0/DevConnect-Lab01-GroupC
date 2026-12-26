# DevConnect API — Lab 01 (Group C)

Spring Boot REST API for **DevConnect** (`com.devconnect.DevConnect`) implementing both the **Developer** and **Project** modules with layered DTO boundaries, JPA persistence, and relationship/skill queries.

- **Group:** Group C (`ayushsharmasst/DevConnectGroupC`)
- **Java / Spring Boot:** Java 17+, Spring Boot 4.1.2

## Setup & Database Configuration

### Option 1: Zero-Config Local Run (H2 File-Backed Relational DB)
By default, `application.properties` uses a local file-backed H2 relational database (`jdbc:h2:file:./data/devconnect;DB_CLOSE_ON_EXIT=FALSE`) so records persist across application restarts without requiring an external database server.

```bash
./mvnw spring-boot:run
```

### Option 2: PostgreSQL
Activate the `postgres` profile and supply credentials via environment variables (no credentials are committed):

```bash
export DB_URL=jdbc:postgresql://localhost:5432/devconnectc
export DB_USERNAME=devconnect_c
export DB_PASSWORD=<your-password>
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

### Running Tests
```bash
./mvnw test
```

## API Endpoints

### Developer Module (`/api/v1/developers`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/developers` | Create a developer profile (`201 Created`, `409` on duplicate email/phone) |
| `GET` | `/api/v1/developers` | List developers (`page`, `size`, `sort`, `order`) |
| `GET` | `/api/v1/developers/{id}` | Retrieve developer by ID (`200 OK`, `404` if missing) |
| `PUT` | `/api/v1/developers/{id}` | Full replacement of developer profile (`200 OK`, `404` if missing, `409` on duplicate email/phone) |
| `PATCH` | `/api/v1/developers/{id}` | Partial update of developer profile (`200 OK`) |
| `GET` | `/api/v1/developers/search?skill=...` | Case-insensitive skill search |

### Project Module (`/api/v1/projects`)
| Method | Endpoint | Description |
|---|---|---|
| `POST` | `/api/v1/projects` | Create a project for an existing `ownerId` (`201 Created`, `404` if owner missing, `409` on duplicate title per owner) |
| `GET` | `/api/v1/projects` | List all projects (`200 OK`) |
| `GET` | `/api/v1/projects/{projectId}` | Retrieve project by ID (`200 OK`, `404` if missing) |
| `PUT` | `/api/v1/projects/{projectId}` | Full replacement of project (`200 OK`) |
| `PATCH` | `/api/v1/projects/{projectId}` | Partial update of project (`200 OK`) |
| `GET` | `/api/v1/projects/search?skill=...` | Case-insensitive distinct skill search |
| `GET` | `/api/v1/projects/developer/{developerId}` | List projects owned by developer (`200 OK`, `404` if developer missing) |

## DTO Contracts & `PATCH` Null Policy

- **Developer Request DTOs** (`CreateDeveloperRequest`, `UpdateDeveloperRequestDTO`, `PatchDeveloperRequestDTO`):
  - `name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience` (required on create/replace), optional `city`, `githubUrl`, `linkedInUrl`, `skills` (`List<String>`).
- **Developer Response DTO** (`DeveloperResponseDTO`):
  - `developerId`, `developerName`, `developerEmail`, `developerPhoneNumber`, `bio`, `city`, `skills`, `githubUrl`, `linkedInUrl`, `yearsOfExperience`, `createdAt`, `updatedAt`.
- **Project Request DTOs** (`CreateProjectRequestDTO`, `ReplaceProjectRequestDTO`, `PatchProjectRequestDTO`):
  - `projectTitle`, `projectDescription`, `ownerId` (required on create/replace), optional `skills` (`List<String>`), `gitHubUrl`, `memberIds` (`List<Long>`).
- **Project Response DTO** (`ProjectResponseDTO`):
  - `projectId`, `projectTitle`, `projectDescription`, `skills`, `ownerId`, `ownerName`, `gitHubUrl`, `memberIds`, `projectCreatedAt`.
- **PATCH Semantics:**
  - Omitted fields remain unchanged.
  - Explicit `null` on required fields (`name`, `email`, `phoneNumber`, `bio`, `yearsOfExperience` for developers; `projectTitle`, `projectDescription`, `ownerId` for projects) or on collection fields (`skills`, `memberIds`) is rejected with `400 Bad Request` (pass `[]` to clear `skills` or `memberIds`).
  - Explicit `null` on optional nullable fields (`city`, `githubUrl`, `linkedInUrl`, `gitHubUrl`) clears the value.
  - Server-managed fields (`id`/`projectId`, `createdAt`/`projectCreatedAt`) are preserved across updates.

## Verification & Postman Collection

- Automated integration tests in `src/test/java/com/devconnect/DevConnect/DevConnectApplicationTests.java` verify CRUD, `PUT` vs `PATCH`, skill search, projects-by-developer lookup, `404` missing resources, `409` duplicate conflicts, and DTO boundaries.
- Live HTTP verification + restart persistence were verified against the running Spring Boot server.
- Import `postman/DevConnect_Lab01_Postman_Collection.json` into Postman to run the full request checklist.
