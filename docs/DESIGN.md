# Technical Design: Candidate Hub

## 1. Overview

A small REST service to create, view, update, delete, search and filter candidate records, intended as the core of a recruitment data store.

**In scope:** CRUD, free-text search, multi-criteria filtering, pagination and sorting, validation, persistent storage, automated tests.


**Assumptions**
1. Email uniquely identifies a candidate, case-insensitively, among active (non-deleted) candidates.
2. Multiple filters combine with AND. The `skills` filter requires a candidate to have **all** listed skills.
3. Free-text search is a case-insensitive substring match on first name, last name, current title and current company.
4. Current expected scale is thousands to low hundreds of thousands of records.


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
- **Real PostgreSQL for tests:** tests run against a separate local `candidatehub_test` database, so indexes and queries behave as in production.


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
- **Pagination:** offset-based with a maximum page size of 100, which is acceptable at current scale. Keyset pagination is the planned change for deep pages (section 9).
- **Sorting:** only whitelisted fields are accepted, so clients cannot sort on arbitrary columns.
- **Entities are never returned directly;** request and response DTOs keep the API stable when the schema changes.


## 4. Error Handling and Validation

- Request DTOs carry Jakarta Bean Validation constraints (required fields, email format, lengths, ranges).
- Domain exceptions map to HTTP codes in one global handler: not found -> 404, duplicate email -> 409, invalid input -> 400.
- Duplicate email is enforced by the database unique index and the resulting violation is translated, so concurrent creates cannot both succeed.
- Unexpected errors return a generic 500 with no stack trace; for details check the logs.


## 5. Security, Logging, Performance

**Security**
- All queries are parameterized (JPA/Specifications), preventing SQL injection.
- Input is validated and length-bounded; sort fields are whitelisted; page size is capped.
- Candidate data is treated as personal data: email and phone are not written to logs.

**Logging:** SLF4J, with a per-request correlation ID in the log context. Levels: INFO for lifecycle events, WARN for client errors, ERROR for unexpected failures.

**Performance:** mandatory pagination, indexes matched to the filters, N+1 avoidance when loading skills (fetch join or entity graph).










Technical Design: Candidate Management Service





1\. Overview



A small REST service to create, view, update, delete, search and filter candidate records, intended as the core of a recruitment data store.



In scope: CRUD, free-text search, multi-criteria filtering, pagination and sorting, validation, persistent storage, automated tests.



Out of scope: user accounts and authentication, resume upload and parsing, a UI, multi-tenancy, hiring workflows. The brief asks for a small application, so these are described in the scaling plan instead of built.





Assumptions



Email uniquely identifies a candidate, case-insensitively.

Multiple filters combine with AND. The skills filter requires a candidate to have all listed skills, since recruiters usually narrow down by required skills.

Free-text search is a case-insensitive substring match on first name, last name, current title and current company.

Current expected scale is thousands to low hundreds of thousands of records.





2\. Architecture



A modular monolith with a conventional layered structure.



Client -> Controller -> Service -> Repository -> DB





Stack and rationale



Java 17 / Spring Boot 3: mainstream, fast to build, easy to maintain and defend.

PostgreSQL: relational data with strong indexing; clear scaling path.

Spring Data JPA Specifications: composable, type-safe dynamic filters with parameterized queries (no string-built SQL).





3\. API Design



Base path /api/v1, resource-oriented, JSON.



Eg: POST	/candidates		201

&#x20;   GET		/candidates/{id}	200

&#x20;   GET		/candidates		200, paged

