# Home Repair Service Hub

Lab 03 extends the Lab 02 Spring Boot API for customer profiles and repair requests. It uses Java 17, PostgreSQL, Spring Data JPA, DTOs, validation, database pagination, and centralized error handling.

## Requirements and startup

- Java 17
- PostgreSQL
- Maven Wrapper (included)

Create a PostgreSQL database named `homerepairhub`, then configure credentials in PowerShell:

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_local_password"
./mvnw.cmd spring-boot:run
```

The service listens on port 8080. Set `SPRING_DATASOURCE_URL` and `PORT` to override the defaults. Hibernate updates the schema on startup. Keep database credentials out of source control.

## Validation rules

Create and PUT require all editable values. Name/title must contain 2–100 characters after trimming. Description must contain 5–1000 characters after trimming. Email must be valid and no longer than 254 characters. Tags are required arrays with at most 10 entries; each tag must contain 1–40 nonblank characters after trimming. Owner IDs are positive integers and must identify an existing profile.

PATCH validates supplied values, preserves omitted fields, rejects explicit `null` for any supplied detail, accepts `[]` to clear tags, and accepts `{}` as a no-op. Invalid bodies, IDs, tags, page values, and sizes return 400 before any changes are saved. Emails are normalized to lowercase and have a database unique constraint, so case-only duplicates return 409.

## Routes

| Method | Path | Method name | Response |
| --- | --- | --- | --- |
| POST | `/api/profiles` | `create` | `CustomerProfileResponse`, 201 |
| GET | `/api/profiles` | `findAll` | `CustomerProfilePageResponse`, 200 |
| GET | `/api/profiles/{id}` | `findById` | `CustomerProfileResponse`, 200 |
| PUT | `/api/profiles/{id}` | `replace` | `CustomerProfileResponse`, 200 |
| PATCH | `/api/profiles/{id}` | `patch` | `CustomerProfileResponse`, 200 |
| GET | `/api/profiles/search?tag=plumbing` | `searchByTag` | `CustomerProfilePageResponse`, 200 |
| POST | `/api/listings` | `create` | `RepairRequestResponse`, 201 |
| GET | `/api/listings` | `findAll` | `RepairRequestPageResponse`, 200 |
| GET | `/api/listings/{id}` | `findById` | `RepairRequestResponse`, 200 |
| PUT | `/api/listings/{id}` | `replace` | `RepairRequestResponse`, 200 |
| PATCH | `/api/listings/{id}` | `patch` | `RepairRequestResponse`, 200 |
| GET | `/api/listings/search?tag=plumbing` | `searchByTag` | `RepairRequestPageResponse`, 200 |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | `RepairRequestPageResponse`, 200 |

All five collection routes accept `page` (default 0, minimum 0) and `size` (default 10, range 1–100). Results are filtered in PostgreSQL, sorted by generated ID ascending, then mapped to page DTOs. Search matches one complete tag case-insensitively. Out-of-range pages have empty `content` and retain the correct totals. With no matches, `totalPages` is 0 and both `first` and `last` are true.

Page response JSON uses `content`, `page`, `size`, `totalElements`, `totalPages`, `first`, and `last`. Profile and listing content remains the Lab 02 response DTO shape. Listing responses include the owner ID and name.

## Errors

`GlobalExceptionHandler` returns `{ "status", "message", "path", "errors" }`. Validation responses include an `errors` object mapping field or parameter names to messages. Not-found errors are 404, duplicate profile emails are 409, invalid requests are 400, and unexpected failures return a safe 500 message while the cause is logged server-side. Framework HTTP statuses such as 405 and 415 are preserved.

## Example bodies

```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "areaTags": ["north-district"]
}
```

```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "repairCategoryTags": ["plumbing"],
  "ownerId": 1
}
```

Use [`requests.http`](requests.http) with VS Code REST Client for valid Lab 02 flows, pagination, empty/out-of-range results, malformed input, invalid POST/PUT/PATCH, missing IDs/owners, duplicate email, and mixed-case tag searches. The integration tests also simulate an unexpected failure to verify the 500 response.

## Verification

Run the full MockMvc API suite against an isolated in-memory H2 database:

```powershell
./mvnw.cmd test
```

Package the application with:

```powershell
./mvnw.cmd package
```

The tests cover all five paginated routes, totals, empty and out-of-range pages, search, owner filtering, validation and persistence behavior, duplicate email, malformed requests, missing resources, and the safe 500 handler.

## Submission

Push the final code and this README to the lab GitHub repository. Submit the repository URL and the full hash of the pushed commit using the Lab 03 submission form. Confirm that the instructor can access the repository.
