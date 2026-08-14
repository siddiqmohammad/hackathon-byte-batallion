# Byte Battalion — Hackathon and Tech Event Management Platform (Backend)

A production-style **Spring Boot 3 REST API** backend for running a hackathon end-to-end:
registration → team formation → problem statement selection → submission → judging → leaderboard → organizer dashboard.

This is a **backend-only** project. It is built to be consumed by a separate React frontend (CORS is pre-configured for `localhost:3000` / `localhost:5173`).

---

## 1. Project Overview

Organizing a hackathon manually (forms + spreadsheets + messaging apps) is painful. This backend gives organizers a single API-driven platform that handles:

- Participant registration & role-based login (JWT)
- Team creation, joining, leaving, and membership rules
- Problem statement / track management and single-selection-per-team enforcement
- Submission drafts, final submission, and deadline locking
- Multi-judge scoring against 5 weighted criteria, with backend-calculated totals
- An automatically recalculated leaderboard with tie handling
- Organizer dashboard & analytics endpoints (Chart.js-friendly JSON)

## 2. Technology Stack

| Layer | Technology |
|---|---|
| Language | Java 17/21 |
| Framework | Spring Boot 3.3.x |
| Persistence | Spring Data JPA + Hibernate |
| Database | MySQL (`hackathon_db`) |
| Security | Spring Security 6 + JWT (jjwt 0.12.x) |
| Password hashing | BCrypt |
| Validation | Jakarta Bean Validation |
| Docs | springdoc-openapi (Swagger UI) |
| Build | Maven |
| Boilerplate | Lombok |
| Tests | JUnit 5 + Mockito + H2 (in-memory) |

## 3. Architecture

Clean layered architecture, no business logic in controllers:

```
Controller → Service (interface) → Service.impl → Repository → Database
```

Package layout:

```
com.bytebattalion.hackathon
├── config          (SecurityConfig, CorsConfig, OpenApiConfig, DataInitializer)
├── controller       (REST endpoints)
├── dto/request       (validated request payloads)
├── dto/response      (clean response payloads — entities are never exposed directly)
├── entity           (JPA entities)
├── enums            (Role, TeamMemberRole, SubmissionStatus, EventStatus)
├── exception        (custom exceptions + @RestControllerAdvice global handler)
├── repository       (Spring Data JPA repositories)
├── security         (JwtService, JwtAuthenticationFilter, CustomUserDetailsService, SecurityUser)
├── service           (interfaces)
├── service/impl      (implementations — all business rules live here)
└── util             (ApiResponse<T> wrapper)
```

## 4. Database Design

**Entities:** `User`, `Team`, `TeamMember`, `ProblemStatement`, `Submission`, `Event`, `JudgeAssignment`, `Score`.

**Relationships:**

```
User 1───* TeamMember *───1 Team
Team *───1 ProblemStatement          (a team selects exactly one problem statement)
Team 1───1 Submission                (one final submission per team)
Submission 1───* Score *───1 User(JUDGE)
Submission 1───* JudgeAssignment *───1 User(JUDGE)   (controls who is allowed to score)
Event                                 (holds startDate/endDate/submissionDeadline, enforced server-side)
```

Key constraints:
- `users.email` — unique
- `teams.team_code` — unique (auto-generated, e.g. `TEAM-9F3KQ2`)
- `team_members.user_id` — unique (a participant can only be on **one** team at a time)
- `submissions.team_id` — unique (one submission per team)
- `scores(submission_id, judge_id)` — unique (a judge can only score a submission once)
- `judge_assignments(judge_id, submission_id)` — unique (no duplicate assignment)

Hibernate creates/updates the schema automatically (`ddl-auto=update`). `DataInitializer` seeds sample data on first run.

## 5. Roles & Permissions

| Role | Can do |
|---|---|
| `ADMIN` / `ORGANIZER` | Manage events, problem statements, judges, view dashboard & analytics |
| `TEAM_LEAD` | Create/manage own team, select problem statement, create/edit/final-submit submission |
| `PARTICIPANT` | Join a team, view problems, view own team |
| `JUDGE` | View assigned submissions, submit scores/comments |

Enforced via Spring Security `hasRole(...)` rules **and** service-layer ownership checks (e.g. only the team lead of *that* team can select a problem or submit).

Registration deliberately **cannot** be used to self-assign `ADMIN` or `JUDGE` — those roles are downgraded to `PARTICIPANT` server-side; admins/judges are provisioned via the seed data (or an admin-managed process).

## 6. Authentication

```
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me      (JWT required)
```

Login response:
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOi...",
    "userId": 1,
    "name": "Arjun Rao",
    "email": "arjun@bytebattalion.com",
    "role": "TEAM_LEAD"
  }
}
```

Send the token on every protected request:
```
Authorization: Bearer <token>
```

## 7. Sample Login Credentials (seeded by `DataInitializer`)

| Role | Email | Password |
|---|---|---|
| ADMIN | `admin@bytebattalion.com` | `Admin@123` |
| JUDGE | `judge1@bytebattalion.com` | `Judge@123` |
| JUDGE | `judge2@bytebattalion.com` | `Judge@123` |
| TEAM_LEAD | `arjun@bytebattalion.com` | `Participant@123` |
| PARTICIPANT | `sneha@bytebattalion.com` | `Participant@123` |
| TEAM_LEAD | `karthik@bytebattalion.com` | `Participant@123` |
| PARTICIPANT | `divya@bytebattalion.com` | `Participant@123` |
| PARTICIPANT | `rohan@bytebattalion.com` | `Participant@123` |

Two sample teams (`Byte Warriors`, `Code Masters`) and two problem statements are also seeded.

## 8. Full API Endpoint List

**AUTH**
```
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me
```

**TEAMS**
```
POST   /api/teams
GET    /api/teams?search=byte
GET    /api/teams/{id}
POST   /api/teams/{teamId}/join
DELETE /api/teams/{teamId}/leave
GET    /api/teams/{teamId}/members
PUT    /api/teams/{teamId}/problem/{problemId}
```

**PROBLEM STATEMENTS** (write ops = ADMIN only, GET is public)
```
POST   /api/problems
GET    /api/problems?track=AI
GET    /api/problems/{id}
PUT    /api/problems/{id}
DELETE /api/problems/{id}
```

**SUBMISSIONS**
```
POST /api/submissions                      (create/update draft — team lead only)
GET  /api/submissions/{id}
GET  /api/submissions/team/{teamId}
GET  /api/submissions?status=SUBMITTED
PUT  /api/submissions/{id}
POST /api/submissions/{id}/final-submit
```

**EVENTS** (ADMIN only for writes)
```
POST   /api/events
GET    /api/events
GET    /api/events/{id}
PUT    /api/events/{id}
DELETE /api/events/{id}
```

**JUDGING**
```
POST /api/judges/assign                     (ADMIN only)
GET  /api/judges/assigned-submissions        (JUDGE)
POST /api/scores/submission/{submissionId}   (JUDGE — assigned judges only, once per submission)
GET  /api/scores/submission/{submissionId}
```

**LEADERBOARD** (public)
```
GET /api/leaderboard
GET /api/leaderboard?track=AI
GET /api/leaderboard?sort=asc|desc
```

**DASHBOARD**
```
GET /api/admin/dashboard   (ADMIN only)
```

**ANALYTICS**
```
GET /api/analytics/registrations
GET /api/analytics/teams-by-track
GET /api/analytics/leaderboard
```

## 9. Sample API Requests / Responses

**Register**
```http
POST /api/auth/register
Content-Type: application/json

{
  "name": "John Doe",
  "email": "john@gmail.com",
  "password": "Passw0rd!",
  "collegeOrCompany": "ABC College",
  "skills": "Java, React",
  "role": "PARTICIPANT"
}
```

**Create Team**
```http
POST /api/teams
Authorization: Bearer <token>

{ "teamName": "Byte Warriors" }
```

**Select Problem Statement**
```http
PUT /api/teams/5/problem/2
Authorization: Bearer <team-lead-token>
```

**Submit Score** (backend computes `totalScore`/`averageScore` — never trust client totals)
```http
POST /api/scores/submission/12
Authorization: Bearer <judge-token>

{
  "innovationScore": 8,
  "technicalScore": 9,
  "uiuxScore": 8,
  "problemSolvingScore": 9,
  "presentationScore": 8,
  "comments": "Solid execution, clean UI."
}
```
Response `data`:
```json
{
  "totalScore": 42,
  "averageScore": 8.4,
  ...
}
```

**Standard success envelope:**
```json
{ "success": true, "message": "Team created successfully", "data": { ... } }
```

**Standard error envelope:**
```json
{
  "timestamp": "2026-08-13T10:15:30",
  "status": 400,
  "error": "Bad Request",
  "message": "Team already has a problem statement",
  "path": "/api/teams/5/problem/2"
}
```

## 10. Submission Deadline Behavior

- `Event.submissionDeadline` drives locking. If **no** event exists yet, submissions are allowed by default (so you can demo before configuring an event).
- If the current time is past every configured event's `submissionDeadline`, drafts/edits are rejected and the submission is flipped to `LOCKED`.
- `final-submit` is idempotent-safe: only one final submission is allowed per team, enforced by submission `status`.

## 11. Leaderboard Calculation

- For each team's submission, all judge `Score.averageScore` values are averaged again → the leaderboard's `averageScore`.
- Ranks are assigned densely with **tie handling** (equal scores share the same rank; the next distinct score continues at the correct position).
- Recomputed on every `GET /api/leaderboard` call — there's no stale cached rank.

## 12. Database Setup / MySQL Configuration

1. Install MySQL locally (or use Docker: `docker run -p 3306:3306 -e MYSQL_ROOT_PASSWORD=root -d mysql:8`).
2. The app auto-creates the schema `hackathon_db` on first run (`createDatabaseIfNotExist=true` in the JDBC URL), and Hibernate creates/updates tables.
3. Update credentials in `src/main/resources/application.properties` if your local MySQL user/password differ from `root`/`root`:

```properties
spring.datasource.url=jdbc:mysql://localhost:3306/hackathon_db?createDatabaseIfNotExist=true&useSSL=false&serverTimezone=UTC
spring.datasource.username=root
spring.datasource.password=root
```

## 13. How to Run

**Prerequisites:** JDK 17+, Maven 3.8+, MySQL running locally.

```bash
# 1. Unzip and enter the project
cd hackathon-backend

# 2. Build
mvn clean install

# 3. Run
mvn spring-boot:run
```

The API starts on **http://localhost:8080**.

Import directly into IntelliJ IDEA / Eclipse / VS Code / Spring Tool Suite as a **Maven project** — no extra configuration needed beyond the MySQL credentials above.

> **Note on verification:** this project was generated and manually reviewed in a sandboxed environment without internet access to Maven Central, so an actual `mvn compile` could not be executed here. The code has been carefully checked for API/version consistency (Spring Boot 3.3.4, jjwt 0.12.5, springdoc 2.6.0, Jakarta namespace throughout). Please run `mvn clean install` as your first step and open an issue/fix quickly if any dependency version needs bumping in your environment.

## 14. Swagger

Once running:
```
http://localhost:8080/swagger-ui/index.html
```
Click **Authorize**, paste `Bearer <your JWT>`, and all protected endpoints become callable directly from the UI.

## 15. CORS Configuration

Configured in `config/CorsConfig.java` for:
```
http://localhost:3000   (Create React App)
http://localhost:5173   (Vite)
```
Add more origins by editing the `ALLOWED_ORIGINS` list in that file.

## 16. React Frontend Integration

- All endpoints return the consistent `{ success, message, data }` envelope — easy to build a generic Axios/Fetch wrapper around.
- Store the JWT (e.g. in memory or `httpOnly`-style handling on your end) and attach `Authorization: Bearer <token>` to every request after login.
- Public (no-auth) endpoints: `/api/auth/register`, `/api/auth/login`, `GET /api/problems/**`, `GET /api/leaderboard/**`.
- Everything else requires a valid JWT; role mismatches return `403 Forbidden` with the standard error envelope.
- Pagination isn't required by the current spec set but the layered service structure makes it straightforward to add (`Pageable` params) if your frontend needs it later.

## 17. Testing

Run all tests:
```bash
mvn test
```

Included:
- `HackathonApplicationTests` — Spring context load smoke test (H2 in-memory profile).
- `ScoreServiceImplTest` — verifies backend-side total/average calculation (`42` / `8.4`) and that unassigned judges are rejected (Mockito).

Extend this suite with more Mockito-based unit tests per module (registration, team joining, deadline locking, leaderboard) following the same pattern.

## 18. Important Security Rules Enforced

- Passwords are BCrypt-hashed and never serialized in responses (`@JsonIgnore`).
- JWT required for all endpoints except the public list above.
- Self-registration cannot grant `ADMIN`/`JUDGE` roles.
- Only the team lead can select a problem statement or perform the final submission.
- A participant cannot belong to two teams at once (unique constraint + service check).
- Judges can only score submissions they are explicitly assigned to, and only once each.
- Scores/totals are always computed server-side — the API ignores any client-sent total.
- Deadlines are enforced in the service layer, not trusted from the frontend.

---

**Codegnan Vizag — Byte Battalion Hackathon**

## Added platform features

### 1. Application logging
- SLF4J/Logback logs for authentication, teams, submissions, scoring, notifications and API errors.
- Request logging includes HTTP method, endpoint, response status and duration without logging passwords or JWTs.
- Log files are written to `logs/hackathon-backend.log` and `logs/hackathon-backend-error.log` with rolling archives under `logs/archive/`.

### 2. Notifications
Authenticated endpoints:
- `GET /api/notifications?unreadOnly=false&limit=50`
- `GET /api/notifications/unread-count`
- `PUT /api/notifications/{id}/read`
- `PUT /api/notifications/read-all`

Notifications are generated for registration, team creation/join/leave, problem selection, final submission and evaluation.

### 3. Team availability
`GET /api/teams?availableOnly=true` returns only teams with free slots.
Every team response now includes:
- `currentSize`
- `maxSize`
- `availableSlots`
- `available`

Example: a 3/4 team returns `availableSlots: 1` and `available: true`.


## Team Technology Filtering

The team search endpoint now supports filtering by a technology/skill in addition to the existing team-name and availability filters.

### Endpoint

`GET /api/teams`

### Query parameters

- `search` — optional team-name search
- `technology` — optional technology/skill, matched case-insensitively against team members' `skills`
- `availableOnly` — optional boolean; when `true`, only teams with available slots are returned

### Examples

```text
GET /api/teams?technology=React
GET /api/teams?technology=Java&availableOnly=true
GET /api/teams?search=Byte&technology=Spring&availableOnly=true
```

Technology matching uses the existing `User.skills` field, so no database migration or new Technology entity is required for this feature.
