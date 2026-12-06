# Take Home

A backend-first app for gig workers to record shift earnings and review historical income summaries. Projection calculations and the UI are planned for later work.

## Run locally

### Prerequisites

- Java 21
- Maven
- Docker Compose

### Start the API

1. Start MySQL and Keycloak:

   ```sh
   docker compose up -d mysql keycloak
   ```

2. Wait until MySQL is healthy and Keycloak is ready. You can check MySQL with `docker compose ps` and Keycloak with:

   ```sh
   curl --fail --silent --show-error http://localhost:8081/realms/take-home/.well-known/openid-configuration
   ```

3. Start Spring Boot:

   ```sh
   mvn spring-boot:run
   ```

The API listens on `http://localhost:8080`. Local defaults connect to the Compose MySQL database and use the `http://localhost:8081/realms/take-home` OIDC issuer. Override `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, or `OIDC_ISSUER_URI` through environment variables when using different local services.

The imported Keycloak realm has development-only users, including `worker-one` / `worker-one-dev-password`. Use these only for local development. Request a token with:

```sh
curl --request POST \
  http://localhost:8081/realms/take-home/protocol/openid-connect/token \
  --header 'Content-Type: application/x-www-form-urlencoded' \
  --data-urlencode 'grant_type=password' \
  --data-urlencode 'client_id=take-home-api' \
  --data-urlencode 'username=worker-one' \
  --data-urlencode 'password=worker-one-dev-password'
```

Copy the returned `access_token` into an `Authorization: Bearer <token>` header. Set up the worker profile before creating shifts:

```sh
curl --request PUT http://localhost:8080/api/v1/me/profile \
  --header 'Authorization: Bearer <token>' \
  --header 'Content-Type: application/json' \
  --data '{"currency":"USD","timeZone":"UTC"}'
```

Replace the sample currency and time zone with the worker's values.

Stop the local services with `docker compose down`. Named database volumes are retained.

## Test

```sh
mvn test
mvn -Pkarate test
```

`mvn test` runs JUnit tests. The MySQL persistence test uses Testcontainers and is skipped if Docker is unavailable. The Karate profile starts the real API in-process with H2 and test-only mock bearer tokens, so it does not require Docker, MySQL, Keycloak, or a separately started API. Those mock tokens do not test Keycloak token validation.

## Current API

- `GET` and `PUT /api/v1/me/profile` read or configure the worker's ISO currency and time zone.
- `/api/v1/shifts` supports create, read, update, delete, and date-range listing of manually entered shifts.
- `GET /api/v1/income/summary?from=YYYY-MM-DD&to=YYYY-MM-DD&groupBy=DAY|WEEK|MONTH|YEAR` returns period earnings, hours, recorded distance, and weighted gross-per-hour/km rates. Weeks start Monday.
- All routes require an authenticated worker. Profile and shift access is scoped to the verified OIDC subject.

Multi-role work profiles (platform plus work type) are planned; the current API has one optional platform label per shift and combines a worker's shifts in summaries. See [TASK_TRACKER.md](TASK_TRACKER.md).

## Project docs

- [CONTRIBUTING.md](CONTRIBUTING.md) — change and test workflow
- [ARCHITECTURE.md](ARCHITECTURE.md) — components and current income data flow
- [UI_PLAN.md](UI_PLAN.md) — proposed first UI wireframe and visual direction for review
- [ui-wireframe.html](ui-wireframe.html) — clickable, sample-data-only HTML prototype
- [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md) — product assumptions and open decisions
- [TASK_TRACKER.md](TASK_TRACKER.md) — planned work
- [AGENTS.md](AGENTS.md) — repository working rules
