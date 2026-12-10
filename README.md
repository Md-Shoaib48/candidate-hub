# Candidate Management Service

A REST API for managing candidate records: create, view, update, delete, search and filter. Built with Java, Spring Boot and PostgreSQL.


## Tech Stack

Java 17, Spring Boot 3.5.16, Spring Data JPA, PostgreSQL 18, Maven, springdoc-openapi.

## Prerequisites

- JDK 17
- Maven 3.9+
- PostgreSQL 18 (13 or newer should work), running locally on port 5432

## Database Setup (one time)

Install PostgreSQL, start it, then create the development and test databases:

```bash
psql -U postgres -f scripts/setup-db.sql
```

This creates the user `candidatehub` and two databases: `candidate_hub` (the app) and `candidate_hub_test` (automated tests) and also
a user with username `recruiter@chub.com` and password `recruiter` to generate a JWT token and test against the secured API's (if enabled).


## Steps to Run the Application

1. **Extract the project** `.zip` file and open a terminal in the project root (`candidate-hub`).
2. **Set up PostgreSQL databases and seed the demo user** (one-time setup, with PostgreSQL running on port `5432`):
   ```bash
   psql -U postgres -f scripts/setup-db.sql
   ```
   *(Creates user `candidatehub`, databases `candidate_hub` and `candidate_hub_test`, the `users` table in `candidate_hub`, and a demo user `recruiter@chub.com` / `recruiter` for generating JWT tokens via `POST /candidate-hub/auth/v1/users/signin`.)*
3. **Build and resolve Maven dependencies**:
   ```bash
   mvn clean install -DskipTests
   ```
   *(If you want to run the full test suite then run `mvn clean install`.)*
4. **Start the application**:
   ```bash
   mvn spring-boot:run
   ```
5. **Access the application**:
   - Base URL: http://localhost:8085/candidate-hub
   - Health Check: http://localhost:8085/candidate-hub/actuator/health
   - Swagger UI: http://localhost:8085/candidate-hub/swagger-ui.html

> **Note — Enabling JWT Authentication:**
> JWT authentication is currently bypassed (`permitAll` on all endpoints). To enable it:
> 1. Open `src/main/java/com/candidatehub/security/config/SecurityConfiguration.java`.
> 2. Comment out line 37 (`.requestMatchers("/**").permitAll())`) and uncomment line 38 (`.requestMatchers(ALLOWED_API_WHITELIST).permitAll().anyRequest().authenticated())`).
> 3. Restart the app, register a user via `POST /candidate-hub/auth/v1/users/register` (or sign in via `POST /candidate-hub/auth/v1/signin` if `recruiter@chub.com` / `recruiter` exists), and pass `Authorization: Bearer <token>` on `/api/v1/**` requests.


Tests run against the separate `candidate_hub_test` database on the same local PostgreSQL, so migrations, indexes and queries are verified on the same engine used in production and development data is never touched.



