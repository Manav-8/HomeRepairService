# Home Repair Service Hub

Lab 02 Spring Boot REST API for customer profiles and repair requests. The API uses Java 17, PostgreSQL, Spring Data JPA, a service layer, and request/response DTOs. Entities stay inside the persistence/service layers and are never returned from controllers.

## Requirements

- Java 17
- PostgreSQL
- Maven Wrapper (included)

## Database and startup

Create a PostgreSQL database named `homerepairhub`, or set `SPRING_DATASOURCE_URL` to another database. Configure the database user and password in the current PowerShell session:

```powershell
$env:DB_USERNAME = "postgres"
$env:DB_PASSWORD = "your_local_password"
```

Then run the app from this folder:

```powershell
./mvnw.cmd spring-boot:run
```

The API listens on port 8080 by default. `SPRING_DATASOURCE_URL` and `PORT` can override the JDBC URL and port. Hibernate updates the local schema on startup. Do not put database credentials in source control.

## Data model and update decisions

- A `CustomerProfile` has a generated ID, name, unique contact email, general service area description, and area tags.
- A `RepairRequest` has a generated ID, title, problem description, repair category tags, and a required `owner` relationship to an existing profile. One profile can own many requests.
- Tags are stored in relational collection tables. Search compares one complete tag case-insensitively and returns each matching record once.
- Emails are trimmed and stored in lowercase, so case-only variants conflict. A duplicate email returns 409.
- PUT replaces all editable values and requires the complete body. PATCH changes only non-null values. In PATCH, explicit `null` is treated like omission; use an empty tag array `[]` to clear tags. Required text fields cannot be cleared.
- Profile and listing responses are DTOs. Listing responses include `ownerId` and `ownerName`.

## API routes

All routes below are exact paths (there is no `/api/v1` prefix).

| Method | Path | Controller method | Result |
| --- | --- | --- | --- |
| POST | `/api/profiles` | `create` | Create profile, 201 |
| GET | `/api/profiles` | `findAll` | List profiles, 200 |
| GET | `/api/profiles/{id}` | `findById` | Get profile, 200 |
| PUT | `/api/profiles/{id}` | `replace` | Replace profile, 200 |
| PATCH | `/api/profiles/{id}` | `patch` | Partially update profile, 200 |
| GET | `/api/profiles/search?tag=north-district` | `searchByTag` | Case-insensitive exact tag search, 200 |
| POST | `/api/listings` | `create` | Create repair request, 201 |
| GET | `/api/listings` | `findAll` | List requests, 200 |
| GET | `/api/listings/{id}` | `findById` | Get request, 200 |
| PUT | `/api/listings/{id}` | `replace` | Replace request, 200 |
| PATCH | `/api/listings/{id}` | `patch` | Partially update request, 200 |
| GET | `/api/listings/search?tag=plumbing` | `searchByTag` | Case-insensitive exact tag search, 200 |
| GET | `/api/listings/by-owner/{ownerId}` | `findByOwnerId` | Requests for an existing profile, 200 |

An empty list or search result is `200 []`. Invalid request data is 400, a missing profile/request/owner is 404, and a duplicate email is 409. Errors use a JSON body with `timestamp`, `status`, `error`, `message`, and `path`.

### Example request bodies

Create a profile:

```json
{
  "name": "Sam Patel",
  "email": "sam@example.test",
  "description": "Customer in North District",
  "areaTags": ["north-district"]
}
```

Create a listing for the returned profile ID:

```json
{
  "title": "Leaking kitchen tap",
  "description": "Kitchen tap leaks at the base",
  "repairCategoryTags": ["plumbing"],
  "ownerId": 1
}
```

Use [`requests.http`](requests.http) for create, list, get, replace, patch, search, owner lookup, and error checks. Set the database credentials first, then run the requests in order. The REST Client response references carry the generated profile and request IDs into later requests.

## Verification checklist

- Create Sam Patel and the leaking kitchen tap listing; confirm 201 responses and generated IDs.
- List and retrieve both resources; confirm response DTO fields and the listing owner details.
- PUT each resource, then PATCH one field; verify the other fields remain unchanged. Try an empty tag array to clear tags.
- Search with mixed-case `NORTH-DISTRICT` and `PLUMBING`, plus a tag with no matches.
- List requests for the existing profile and an unknown profile.
- Check malformed/invalid input (400), unknown IDs (404), unknown owner (404), and duplicate email (409).
- Restart the application and confirm the records remain in PostgreSQL.

Build/package with:

```powershell
./mvnw.cmd package
```

## Submission

Push the final code and this README to the GitHub repository used for the lab. Submit the repository URL and the full hash of the commit you want graded through the course form. Confirm the instructor can access the repository.
