# Mealplanner

A Spring Boot REST API for managing meals and generating personalized meal plans, with JWT-based authentication.

## Features

- **Auth** — email/password registration and login, JWT access + refresh tokens, logout/revoke, `me` endpoint
- **Meals** — create (with optional image upload), fetch by id, list, and search/filter by name, type, or minimum fiber score
- **Meal plans** — generate a day-by-day plan (7/14/30 days) based on fasting style and optional focus on anti-inflammatory or iron-rich meals
- **API docs** — Swagger UI via springdoc-openapi
- **Persistence** — PostgreSQL with Flyway-managed schema migrations

## Tech stack

- Java 17, Spring Boot 3.4.1
- Spring Web, Spring Security, Spring Data JPA
- PostgreSQL + Flyway
- JJWT (`io.jsonwebtoken`) for token generation/validation
- springdoc-openapi (Swagger UI)
- Maven

## Project structure

```
src/main/java/com/hlulani/mealplanner/
├── api/dto/            # Request/response records
├── config/             # Security, CORS, JWT, static resources, OpenAPI config
├── controller/         # REST controllers (auth, meals, meal-plans)
├── domain/entity/      # JPA entities (Meal, User, RefreshToken, MealType)
├── domain/valueobject/ # Embeddable value objects (Ingredient)
├── exception/          # Global exception handling
├── mapper/             # Entity <-> DTO mapping
├── repository/         # Spring Data repositories + JPA Specifications
├── security/           # JWT service/filter, authenticated user principal
└── service/            # Business logic interfaces + implementations

src/main/resources/
├── db/migration/       # Flyway SQL migrations (V1..V9)
└── application*.yml/properties  # Profile-specific configuration
```

## Getting started

### Prerequisites

- JDK 17+
- Maven (or use the bundled `./mvnw`)
- PostgreSQL 16 (or Docker)

### Run with Docker Compose

Spins up Postgres, pgAdmin, and the app:

```bash
docker compose up --build
```

- App: http://localhost:8080
- pgAdmin: http://localhost:5050 (admin@local.dev / admin)
- Postgres: localhost:5432 (mealplanner / mealplanner)

### Run locally

1. Start a Postgres instance matching `application.properties` (db `mealplanner`, user/password `mealplanner`), or run just the `db` service from Docker Compose:
   ```bash
   docker compose up db
   ```
2. Build and run:
   ```bash
   ./mvnw spring-boot:run
   ```

Flyway will apply all migrations in `src/main/resources/db/migration` automatically on startup.

### API documentation

Once running, browse to:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/v3/api-docs

## Configuration

Key properties (`application.properties`):

| Property | Description |
|---|---|
| `spring.datasource.*` | PostgreSQL connection details |
| `app.jwt.secret` | HMAC signing key for JWTs — **must be changed for any non-local deployment** |
| `app.jwt.access-minutes` | Access token lifetime |
| `app.jwt.refresh-days` | Refresh token lifetime |
| `app.jwt.refresh-cookie-*` | Refresh cookie name/secure/SameSite settings |

Profile-specific overrides live in `application-docker.properties` (used via `SPRING_PROFILES_ACTIVE=docker` in Docker Compose) and `application-local.yml`.

Uploaded meal images are stored on disk under `./uploads` and served at `/uploads/**`.

## API overview

All endpoints are prefixed with `/api/v1`.

### Auth (`/api/v1/auth`) — public

| Method | Path | Description |
|---|---|---|
| POST | `/register` | Create a user, returns access + refresh tokens |
| POST | `/login` | Authenticate, returns access + refresh tokens |
| POST | `/refresh` | Exchange a valid refresh token for a new token pair |
| POST | `/logout` | Revoke a refresh token |
| GET | `/me` | Get the current authenticated user |

### Meals (`/api/v1/meals`) — requires `Authorization: Bearer <access token>`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create a meal (multipart: `meal` JSON part + optional `image` file) |
| GET | `/{id}` | Get a meal by id |
| GET | `/` | List all meals |
| GET | `/search?name=&type=&minFiber=` | Search/filter meals |

### Meal plans (`/api/v1/meal-plans`) — requires auth

| Method | Path | Description |
|---|---|---|
| POST | `/generate` | Generate a meal plan for a given duration, fasting style, and optional health focus filters |

## Security notes

- Stateless JWT auth via a custom `JwtAuthenticationFilter`; passwords are hashed with BCrypt.
- CORS is currently locked to `http://localhost:8100` (the Ionic frontend origin) in `SecurityConfig` — update this for other client origins/environments.
- The `app.jwt.secret` shipped in `application.properties` is a placeholder for local development only; replace it with a securely generated secret (32+ chars) before deploying anywhere shared.
