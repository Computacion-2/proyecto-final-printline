# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

**Icesi Activa** — a full-stack university fitness management platform. Built with Java 21, Spring Boot 4.0.3, Thymeleaf (server-side MVC), Spring Security + JWT (dual auth), JPA/Hibernate, and H2 (in-memory dev database). Packaged as a WAR for Apache Tomcat 10 deployment.

## Build & Run Commands

All commands run from the `activity/` directory:

```bash
# Run in development (embedded Tomcat on port 8080)
mvn spring-boot:run

# Run all tests
mvn test

# Run a single test class
mvn test -Dtest=EventServiceTest

# Run tests with JaCoCo coverage report
mvn clean test jacoco:report
# Report: target/site/jacoco/index.html

# Package WAR for Tomcat deployment
mvn clean package
```

H2 console available at `http://localhost:8080/h2-console` (URL: `jdbc:h2:mem:activitydb`, user: `sa`, no password).

## Architecture

The app has **two parallel stacks** sharing the same service layer:

1. **MVC stack** (`/controller/*.java` + Thymeleaf templates) — session-based auth via Spring Security form login (SecurityFilterChain Order=3)
2. **REST API stack** (`/controller/api/*.java`) — stateless JWT auth, CSRF disabled (SecurityFilterChain Order=2)
3. **H2 console** — open access, Order=1

```
com.icesi.activity/
├── config/SecurityConfig.java      ← 3-chain security setup (critical)
├── controller/                     ← @Controller (Thymeleaf MVC)
├── controller/api/                 ← @RestController (JSON API, JWT)
├── service/                        ← Interfaces (IXxxService) + Impls (XxxServiceImpl)
├── repository/                     ← Spring Data JPA (16 repos)
├── model/                          ← 18 JPA entities
├── dto/                            ← Request/response DTOs (~40+)
├── mapper/                         ← MapStruct DTO mappers
├── security/jwt/                   ← JwtTokenProvider, JwtAuthenticationFilter
└── exception/                      ← Global exception handling
```

**Key pattern:** Every domain has `IXxxService` interface + `XxxServiceImpl` class. Tests mock at the service interface boundary.

## Authentication

- **MVC:** Form login → session cookie. Login at `/auth/login`.
- **REST API:** POST `/api/auth/login` → JWT Bearer token. Include as `Authorization: Bearer <token>` on subsequent requests.
- JWT config in `application.properties`: `app.jwt.secret` and `app.jwt.expiration=86400000` (24h).
- Passwords hashed with BCrypt (strength=12).

## Test Users (from data.sql)

All have password `password123`:

| Email | Role |
|-------|------|
| admin@icesi.edu.co | ADMIN |
| trainer1@icesi.edu.co | TRAINER |
| student1@icesi.edu.co | STUDENT |
| employee1@icesi.edu.co | EMPLOYEE |

## Database & Seed Data

`application.properties` uses `spring.jpa.hibernate.ddl-auto=create` — schema is rebuilt on each startup from JPA entities, then `data.sql` loads seed data (24 permissions, 4 roles, 8 users, sample exercises/routines/events).

## Test Strategy

Tests use JUnit 5 + Mockito. Service tests mock repositories; integration tests load the full Spring context. Coverage thresholds enforced by JaCoCo (80% instruction, 70% branch minimum). Current coverage: ~95% instructions, ~77% branches.

## Postman Collection

`IcesiActiva_Postman_Collection.json` at the repo root covers all 60+ REST endpoints. Import it to test the API — it includes a login step to capture the JWT token.
