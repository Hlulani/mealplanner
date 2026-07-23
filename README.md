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

### Trying it out in Swagger UI

Most endpoints require a JWT, so you need to authenticate before calling them from Swagger:

1. Open http://localhost:8080/swagger-ui.html.
2. Expand **auth-controller** → `POST /api/v1/auth/login`, click **Try it out**, and submit with a valid email/password (see [test user](#test-user) below, or register your own via `/api/v1/auth/register`).
3. Copy the `accessToken` from the response body.
4. Click the **Authorize** button (top right, padlock icon), enter `Bearer <accessToken>` in the value field, and click **Authorize**.
5. All lock icons on protected endpoints (`meal-controller`, `meal-plan-controller`) will now send that token automatically — try `GET /api/v1/meals` or `POST /api/v1/meal-plans/generate`.

Access tokens are short-lived (`app.jwt.access-minutes=2` by default) — if calls start failing with 401, just log in again and re-authorize.

### Test user

For quick testing without registering a new account, an existing user in the local dev database has had its password reset to a known value:

| Email | Password |
|---|---|
| `hlullyr@gmail.com` | `Password123!` |

This only works against the local dev database where this reset was applied. On a fresh database, register a new user yourself via `POST /api/v1/auth/register`.

### Running with the frontend

An Angular/Ionic frontend lives in a sibling directory (`../mealplanner-FE`) and talks to this API at `http://localhost:8080/api/v1` (see its `environment.ts`). To run both together:

1. Start this backend (Docker Compose or `./mvnw spring-boot:run`) so it's listening on port 8080.
2. In `mealplanner-FE`, run the Angular dev server (`ng serve`), which defaults to `http://localhost:4200`.
3. Register or log in from the app UI — it calls `/api/v1/auth/register` and `/api/v1/auth/login` directly, storing the returned tokens in `localStorage` and attaching them as a `Bearer` header on subsequent requests via an HTTP interceptor.

The backend's CORS configuration (`SecurityConfig.corsConfigurationSource()`) explicitly allowlists `http://localhost:4200` (Angular) and `http://localhost:8100` (Ionic serve) as origins. If you run the frontend on a different host/port, add that origin to the list or requests will be blocked by the browser with a CORS error.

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
- CORS is currently locked to `http://localhost:4200` (Angular) and `http://localhost:8100` (Ionic) in `SecurityConfig` — add any other client origins/environments there.
- Failed authentication (bad credentials, unknown user) currently surfaces as a generic `403 Forbidden` rather than `401 Unauthorized`, since no custom `AuthenticationEntryPoint` is configured — worth keeping in mind when debugging login failures from a frontend.
- The `app.jwt.secret` shipped in `application.properties` is a placeholder for local development only; replace it with a securely generated secret (32+ chars) before deploying anywhere shared.
