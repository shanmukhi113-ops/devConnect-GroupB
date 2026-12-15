# DevConnect – Spring Boot Lab 01 (Group B)

**Name:** Shanmukhi  
**Roll number:** 2025BCS10349  
**Group:** B

Developer and Project modules: controllers → services → JPA repositories, with DTOs at the API boundary.

## Setup
1. Java 17+, PostgreSQL running locally.
2. Create the database and user (names are the defaults in `application.properties`):
   ```sql
   CREATE USER devconnect_b WITH PASSWORD 'your-password';
   CREATE DATABASE "devconnectB" OWNER devconnect_b;
   ```
3. Provide the password through an environment variable (nothing secret is committed):
   ```bash
   export DB_PASSWORD='your-password'
   # optional overrides: DB_URL, DB_USERNAME
   ./mvnw spring-boot:run
   ```
4. Tables are created by Hibernate (`ddl-auto=update`). On first start 5 skills are seeded
   (Java, Spring Boot, React, PostgreSQL, Docker). `GET /api/v1/skills` lists their IDs.

## Endpoints
| Method | Path | Success | Errors |
|---|---|---|---|
| POST | `/api/v1/developers` | 201 | 400 missing field, 404 unknown skill id, 409 duplicate |
| GET | `/api/v1/developers` | 200 (204 if none) | |
| GET | `/api/v1/developers/{id}` | 200 | 404 |
| PUT | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/developers/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/developers/search?skill=Java` | 200 (204 if none) | 400 blank skill |
| POST | `/api/v1/projects` | 201 | 400, 404 unknown owner, 409 duplicate |
| GET | `/api/v1/projects` | 200 (204 if none) | |
| GET | `/api/v1/projects/{id}` | 200 | 404 |
| PUT | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| PATCH | `/api/v1/projects/{id}` | 200 | 400, 404, 409 |
| GET | `/api/v1/projects/search?skill=Java` | 200 (204 if none) | 400 |
| GET | `/api/v1/projects/developer/{developerId}` | 200 (204 if none) | 404 unknown developer |
| GET | `/api/v1/skills` | 200 | helper to look up skill IDs |

## DTO contracts
**Developer request (create / PUT / PATCH)**: `name`, `email`, `phoneNumber`, `bio` (required for create & PUT),
`city`, `linkedInUrl`, `githubUrl`, `yearsOfExperience`, `skillIds` (list of skill IDs).
**Developer response**: `developerId, name, email, phoneNumber, bio, city, linkedInUrl, githubUrl,
yearsOfExperience, skills[{skillId,name,category}], createdAt, updatedAt`.

**Project request**: `title`, `description`, `status` (`OPEN|IN_PROGRESS|COMPLETED|CANCELLED`), `ownerId`.
Create: title, description, ownerId required; status defaults to `OPEN`. PUT: all four required.
**Project response**: `projectId, title, description, status, owner{developerId,name,email}, memberCount, createdAt, updatedAt`.

IDs and timestamps are server-controlled and never accepted from the client.

### PUT vs PATCH rules
* **PUT** replaces every client-controllable field (optional fields omitted become null; `skillIds` omitted → no skills).
* **PATCH**: omitted fields stay unchanged. **An explicit `null` is treated exactly like an omitted field** (unchanged),
  so optional fields can't be cleared via PATCH (use PUT). A provided string for a required field must not be blank.
  `skillIds`: omitted/null → unchanged, `[]` → remove all skills, `[1,2]` → replace with these.

## Business rules
* Developer: `email`, `phoneNumber`, `linkedInUrl`, `githubUrl` are unique → 409 (a record never conflicts with itself on update).
* Project: an owner can't have two projects with the same title (case-insensitive) → 409.
* The owner is automatically added as a `ProjectMember` with role `OWNER`. Changing owner demotes the old owner's
  membership to `ADMIN` and makes the new owner an `OWNER` member.
* Project skill search: Project has no skills itself, so a project matches when its owner **or any member** has the skill.
* `projects/developer/{id}` returns projects the developer owns or is a member of (no duplicates).
* Skill search is case-insensitive. Empty search results return 204.

## Checks performed
Run with `postman/DevConnect-Lab01.postman_collection.json` (requests are numbered, run in order), or the equivalent script `./run-checks.sh` (output saved in `check-results.txt`). Tick each after you have run it:

- [x] Developer: create (201), list, get by id, unknown id (404)
- [x] Developer: PUT full update; PATCH one field and confirm the others are unchanged; PATCH `skillIds` to `[]` and back
- [x] Developer: duplicate email → 409; unknown skill id → 404
- [x] Developer: skill search with a matching skill (200) and a non-matching skill (204)
- [x] Project: create (201), list, get by id, unknown id (404), duplicate title for same owner → 409
- [x] Project: PUT full update; PATCH status only and confirm title/description unchanged; PATCH owner
- [x] Project: skill search matching (200) / non-matching (204); projects by developer id; unknown developer → 404
- [x] Restarted the application and confirmed all data is still there (PostgreSQL persistence)
- [x] Checked response JSON has only DTO fields and no recursive/nested entity data

## Incomplete work
None known. (Bean Validation, global exception handling, authentication and pagination are out of scope for this lab.)
