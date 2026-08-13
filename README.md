# Job Portal / ATS (Applicant Tracking System)

A backend-only Job Portal application built with **Java Spring Boot**, allowing recruiters to post jobs and candidates to apply, with application status tracking (Applied → Shortlisted → Rejected/Hired). Secured with **JWT-based authentication** — users log in once and the system automatically identifies who they are and what they're allowed to do.

## Tech Stack

- Java 17
- Spring Boot
- Spring Data JPA (Hibernate)
- Spring Security + JWT (JJWT)
- MySQL
- Swagger / OpenAPI (springdoc-openapi)
- Postman (for API testing)

## Features

- **User Management** — Register and login for Recruiters and Candidates (role-based)
- **Encrypted Passwords** — Passwords are hashed with BCrypt before being stored; never saved as plain text
- **JWT Authentication** — Login returns a token; protected APIs require a valid token in the `Authorization` header
- **Automatic User Identification** — Logged-in user's identity and role are read directly from the token — no need to manually pass candidate/recruiter IDs
- **Role-Based Access Control** — Only RECRUITERs can post jobs and update application status; only CANDIDATEs can apply (enforced both at token level and business logic level)
- **Job Posting** — Recruiters can post job openings
- **Job Applications** — Candidates can apply to jobs
- **Application Tracking** — Application status lifecycle: `APPLIED → SHORTLISTED → REJECTED / HIRED`
- **Filtering** — View all applications for a specific job, or all applications by a specific candidate
- **Pagination** — Job listings can be fetched page-by-page instead of all at once (`/api/jobs/paginated`)
- **API Documentation** — Auto-generated, interactive API docs via Swagger UI

## Project Structure

```
src/main/java/com/jobportal/jobportal/
 ├── entity/        → User, Role, Job, Application, ApplicationStatus
 ├── repository/    → UserRepository, JobRepository, ApplicationRepository
 ├── service/       → UserService, JobService, ApplicationService
 ├── controller/    → UserController, JobController, ApplicationController
 └── security/      → JwtUtil, JwtFilter, SecurityConfig
```

## API Endpoints

| Method | Endpoint | Auth Required | Description |
|--------|----------|----------------|--------------|
| POST | `/api/users/register` | No | Register a new user (Recruiter/Candidate) — password is encrypted before saving |
| POST | `/api/users/login` | No | Login with email and password — returns JWT token |
| POST | `/api/jobs/post` | Yes (RECRUITER) | Recruiter posts a new job (recruiter auto-identified from token) |
| GET | `/api/jobs/all` | Yes | Get all posted jobs |
| GET | `/api/jobs/paginated?page=0&size=5` | Yes | Get jobs page-by-page |
| POST | `/api/applications/apply/{jobId}` | Yes (CANDIDATE) | Candidate applies to a job (candidate auto-identified from token) |
| GET | `/api/applications/all` | Yes | Get all applications |
| PUT | `/api/applications/{id}/status?status=SHORTLISTED` | Yes (RECRUITER) | Recruiter updates application status |
| GET | `/api/applications/job/{jobId}` | Yes | Get all applications for a job |
| GET | `/api/applications/candidate/{candidateId}` | Yes | Get all applications by a candidate |

## How JWT Security Works

1. User registers (password is encrypted with BCrypt before being stored), then logs in with email/password
2. On successful login, the server generates a **JWT token** containing the user's email and role
3. For every subsequent request to a protected endpoint, the client sends this token in the request header:
   ```
   Authorization: Bearer <token>
   ```
4. A custom `JwtFilter` intercepts each request, validates the token, and identifies the user automatically
5. Controllers use `SecurityContextHolder` to read the logged-in user's email — no need to pass candidate/recruiter IDs manually in the request body
6. Role checks (e.g., "only RECRUITER can post jobs or update application status") are enforced in the service layer, returning `403 Forbidden` if violated. Missing/invalid tokens return `401 Unauthorized`.

## How to Run

1. Clone this repository
2. Update `src/main/resources/application.properties` with your MySQL username and password
3. Run the application — database `jobportal_db` and tables are created automatically
4. Access Swagger UI at: `http://localhost:8081/swagger-ui/index.html`
5. Import `postman_collection.json` into Postman to test all APIs directly

## Sample Request — Register User

```json
POST /api/users/register
{
    "name": "Priya",
    "email": "priya@gmail.com",
    "password": "12345",
    "role": "CANDIDATE"
}
```

## Sample Request — Login (returns JWT token)

```json
POST /api/users/login
{
    "email": "priya@gmail.com",
    "password": "12345"
}
```

Response: a JWT token string, e.g. `eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJwcml5YUBnbWFpbC5jb20i...`

## Sample Request — Apply to Job (JWT-secured)

```
POST /api/applications/apply/1
Headers: Authorization: Bearer <token>
(no request body needed — candidate identity comes from the token)
```

## Sample Request — Post Job (JWT-secured, RECRUITER only)

```json
POST /api/jobs/post
Headers: Authorization: Bearer <token>
{
    "title": "Backend Developer",
    "description": "Looking for Java Spring Boot developer",
    "company": "Infosys",
    "salary": 450000
}
```

## Sample Request — Update Application Status (JWT-secured, RECRUITER only)

```
PUT /api/applications/1/status?status=SHORTLISTED
Headers: Authorization: Bearer <token>
(no request body needed — status passed as a query parameter)
```

## Future Improvements

- Add refresh tokens for longer sessions
- Deploy using Docker + Render

## Author

Shabana Sheerin
