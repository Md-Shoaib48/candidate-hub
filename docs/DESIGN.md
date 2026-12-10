# Technical Design: Candidate Hub

## 1. Overview

A small REST service to create, view, update, delete, search and filter candidate records, intended as the core of a recruitment data store.

**In scope:** CRUD, multi-criteria filtering, pagination and sorting, validation, persistent storage, automated tests.


**Assumptions**
1. Email uniquely identifies a candidate, case-insensitively.
2. Multiple filters combine with AND. The `skills` filter requires a candidate to have **all** listed skills.
3. Current expected scale is thousands to low hundreds of thousands of records.


## 2. Architecture

A modular monolith with a conventional layered structure.

```
Client -> Controller -> Service -> Repository -> Database
```

| Layer | Responsibility | Does not |
|---|---|---|
| controller | HTTP mapping, validations, status codes |
| service | business rules, transactions, entity/DTO mapping |
| repository | persistence and dynamic queries | contain business rules |
| dto | API contract, separate from entities | expose entities to clients |

**Tech Stack**
- **Java 17 / Spring Boot 3:** mainstream, fast to build, easy to maintain.
- **PostgreSQL:** relational data with strong indexing; clear scaling path (replicas, partitioning).
- **Spring Data JPA:** composable, type-safe dynamic filters with parameterized queries (no string-built SQL).
- **Real PostgreSQL for tests:** tests run against a separate local `candidate_hub_test` database, so indexes and queries behave as in production.


## 3. API Design

Base path `/api/v1`.

| Method | Path | Success | Errors |
|---|---|---|---|
| POST | /candidates/save | 201 | 409 |
| GET | /candidates/{email} | 200 | 400, 404 |
| GET | /candidates | 200, paged | 400 |
| PUT | /candidates/update | 200 | 404, 409 |
| DELETE | /candidates/delete/{id} | 200 | 400, 404 |
| POST | /skills | 201 | 409 |
| GET | /skills/{id} | 200 | 400, 404 |
| GET | /skills | 200, paged | 400 |
| PUT | /skills/update | 200 | 400, 404, 409 |
| DELETE | /skills/{id} | 200 | 400, 404 |


**Decisions**
- **Pagination:** offset-based with a maximum page size of 100, which is acceptable at current scale. Keyset pagination is the planned change for deep pages.
- **Sorting:** uses a fixed server-side sort (`createdAt DESC, id ASC` for candidates; `skillName ASC` for skills), so clients cannot sort on arbitrary columns.
- **Entities are never returned directly;** request and response DTOs keep the API stable when the schema changes.


## 4. Error Handling and Validation

- Request DTOs carry Jakarta Bean Validation constraints (required fields, email format, lengths, ranges).
- Domain exceptions map to HTTP codes in one global handler: not found -> 404, duplicate email -> 409, invalid input -> 400.
- Duplicate email is enforced by the database unique constraint and the resulting violation is translated, so concurrent creates cannot both succeed.
- Unexpected errors return a generic 500 with no stack trace; for details need to check the logs.


## 5. Security, Logging, Performance

**Security**
- All queries are parameterized (JPA/Specifications), preventing SQL injection.
- Input is validated and length-bounded; sorting is fixed server-side; page size is capped at 100.
- Candidate data is treated as personal data: email and phone are not written to logs.

**Logging:** SLF4J. Levels: INFO for lifecycle events, WARN for client errors, ERROR for unexpected failures.

**Performance:** mandatory pagination, added indexes, N+1 avoidance when loading skills (entity graph).


## 6. Scaling & Evolution Plan

As users and candidate records grow (hundreds of thousands to millions of records, high concurrent traffic), the service can evolve incrementally without a full rewrite:

- **Keyset (cursor) pagination:** Replacing offset-based `PageRequest` with cursor pagination on `(created_at, id)` so deep pages stay fast instead of scanning and discarding rows.
- **Database indexing:** Adding composite and functional indexes on filter columns (`lower(email)`, `lower(country)`, `lower(city)`, `status`, `years_of_experience`, `(created_at, id)`).
- **Distributed caching (Redis):** Cache frequently accessed, low-churn data such as the `Skill` catalog (`SkillResolver` / `/skills`) and hot candidate lookups with TTLs and invalidation on updates.
- **Concurrency control and rate limiting:** Adding `@Version` optimistic locking on `Candidate` (returning `409` on stale updates) and per-user/IP rate limiting at the API Gateway or via Redis on search and auth endpoints.
- **Stateless horizontal scaling:** Because authentication is stateless (JWT), can run multiple app instances behind a load balancer without sticky sessions.
