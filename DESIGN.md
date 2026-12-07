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

