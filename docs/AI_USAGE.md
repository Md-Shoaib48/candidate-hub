# AI-Assisted Development Process
_Candidate Hub - Software Engineer Assignment_

This document describes how AI was used while building Candidate Hub: where it helped, how its output was checked, what I changed, and where I chose not to follow its recommendations. AI was used as an assistant; decisions about scope, design and what to submit were mine.

## 1. Tools used

| Tool | Used for |
|---|---|
| Claude, ChatGPT and Gemini | Planning, design discussion, code review, drafting code and documents in a chat workflow |
| Spring Tool Suite (IDE), local PostgreSQL | Compiling, running and testing everything the AI suggested |

## 2. Where I used AI

The five main areas are 1 to 5. Areas 6 to 8 are additional uses that came up during development.

| Area | How AI helped | My role |
|---|---|---|
| 1. Requirement analysis and planning | Went through the assignment brief point by point, mapped each sentence to a concrete deliverable, and proposed a phased roadmap (setup, CRUD, search and filter, hardening, tests, documentation). | Decided scope, the stack (Java 17, Spring Boot 3, PostgreSQL) and what to defer. |
| 2. Project structure and layers | Suggested the layered structure (controller, service, repository, entity, DTO, exception), package-by-feature versus package-by-layer, and why entities should not be returned directly. | Chose the final layout and wrote the classes. |
| 3. User-friendly error responses | Proposed unchecked custom exceptions, a global exception handler mapping them to 404, 409 and 400, a generic 500 without stack traces, and clear messages. | Wrote my own exception classes and reviewed the status-code mapping. |
| 4. Security configuration | Helped design stateless JWT authentication with Spring Security: filter chain, JWT filter, secret generation and key length, token expiry, and migration of my JWT utility to the current jjwt API. | Wrote the configuration and filter; used AI review to find gaps (invalid-token handling, path mismatches). |
| 5. Project documentation | Produced templates and first drafts of the README, the design document and this document. | Edited them so they describe only what is actually implemented. |
| 6. Review of my own code | Given code for review including entities, services, filter query and security config. It found bugs such as invalid native SQL, a swallowed not-found error and missing transaction handling. | Decided which fixes to apply. |
| 7. Data modelling and search design | Compared filtering approaches (native SQL, JPQL, Specifications), and explained how to save a candidate with a many-to-many skill relationship by finding or creating skills first. | Chose JPQL with optional parameters and the skill handling. |
| 8. Explanations | Explained concepts before I committed to them: Flyway, optimistic locking, Instant versus LocalDateTime, paged responses, constants and helper methods in services. | Used the explanations to decide what to include or defer. |

## 3. How I used it

- Used Claude, Gemini and ChatGPT to get suggestions, then analysed them, decided and implemented.
- Asked for options and trade-offs rather than a single answer, and kept scope decisions myself.
- Asked the AI to review the code and suggest any changes or better ways of doing the same.
- When something failed, got fixes, went through them, then made the necessary changes.
- Asked follow-up questions until I understood a suggestion well enough to explain it.
- In the Global Exception Handler, AI suggested handling a few more exceptions, such as HttpMessageNotReadableException, NoResourceFoundException, MethodArgumentTypeMismatchException, HttpMediaTypeNotSupportedException and others.

## 4. How I validated the output

- Compiled and ran suggestions in the IDE against a local PostgreSQL database. Compile errors (deprecated JWT methods) and runtime exceptions (saving without skills) showed where suggestions did not fit my library versions or entities.
- Checked suggestions against my real environment (JDK 17, PostgreSQL 18, Spring Boot 3.5) and my own entities, and adjusted when they did not match.
- Treated all AI code as an untested draft; the AI itself stated that it had not compiled or run the code.
- Used a second pass: after applying a fix, I sent the updated code back for another review.

## 5. Changes I made to AI-generated output

| What AI produced | What I changed |
|---|---|
| Filter query in JPQL with optional parameters | Adapted names to my conventions, passed an empty list for the unused status filter, used my own InvalidExperienceRangeException and Response wrapper, and kept page and page size as request parameters. |
| JWT utility for the current jjwt API | Adopted the new API, renamed the class to JwtUtils, and kept the secret and expiry in application.properties. |
| Entity drafts | Wrote my own entities (with Lombok and my own table and field names) and used the AI only to review them. |

## 6. Recommendations I did not follow

| AI recommendation | What I did and why |
|---|---|
| Flyway versioned migrations | Let Hibernate manage the schema for now to keep setup simple. Listed as future work before any shared environment. |
| Soft delete and optimistic locking (@Version) | Used hard delete and last-write-wins for this release. Documented both as known limitations and planned next steps. |
| Docker Compose and Testcontainers | Not using Docker. The application runs against a locally installed PostgreSQL. |
| Instant for timestamps | Kept LocalDateTime. It is acceptable for a single-server assignment; I understand it has no time zone and would switch for multi-region use. |
| BigDecimal for years of experience | Kept Float. Values are approximate years, and exact decimal precision is not critical here. |
| JWT secret only from an environment variable | Committed a demo-only secret with an environment-variable override so reviewers can run the app without setup. Marked as demo only in the properties file and documents. |

## 7. Where AI fell short

- It first assumed an environment (Java 21, PostgreSQL 16, Docker) that differed from mine (JDK 17, PostgreSQL 18, no Docker); I corrected it and the setup was adjusted.
- It could not compile or run code, so everything needed local verification, and some code failed on my library versions.
- It overstated one concern (primitive long as a primary key) and corrected itself when I questioned it.
- It first suggested a weak method for generating a random secret and later replaced it with a cryptographic one.

## 8. Reflection

- AI saved the most time on planning, boilerplate, finding bugs in my own code and explaining trade-offs.
- It needed the most care around version-specific APIs, environment assumptions and security details.
- Next time I would keep this log from the first day instead of reconstructing it.
- I can explain every part of the submitted solution, including the parts where I chose a simpler option than the AI suggested.

## 9. Automated tests

AI helped generate the automated tests specifically for testing the candidate-related APIs.
