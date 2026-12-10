# Candidate Management Service

A REST API for managing candidate records: create, view, update, delete, search and filter. Built with Java, Spring Boot and PostgreSQL.


## Tech Stack

Java 17, Spring Boot 3.x, Spring Data JPA, PostgreSQL 18, Maven, springdoc-openapi.

## Prerequisites

- JDK 17
- Maven 3.9+
- PostgreSQL 18 (13 or newer should work), running locally on port 5432

## Database Setup (one time)

Install PostgreSQL, start it, then create the development and test databases:

```bash
psql -U postgres -f scripts/setup-db.sql
```

This creates the user `candidatehub` and two databases: `candidate_hub` (the app) and `candidate_hub_test ` (automated tests).

## Run the Application

```bash
mvn spring-boot:run
```

- App: http://localhost:8085
- Health: http://localhost:8085/candidate-hub/actuator/health
- Swagger UI: http://localhost:8085/candidate-hub/swagger-ui.html


## Run the Tests

```bash
mvn test
```

Tests run against the separate `candidate_hub_test` database on the same local PostgreSQL, so migrations, indexes and queries are verified on the same engine used in production and development data is never touched.



