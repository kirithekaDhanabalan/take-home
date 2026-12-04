# Take Home

A backend-first app foundation for gig workers to record actual shift earnings and review historical income summaries. Projection calculations and the UI are planned for later work.

## Starting technical direction

- Backend: Java with Spring Boot
- Initial database: MySQL
- Persistence design: keep business rules independent of database-specific details, with persistence behind interfaces/adapters so another relational or NoSQL store can be evaluated later.
- Build: Maven; JUnit is the default Java test framework, and Karate is enabled with the `karate` Maven profile.
- Authentication: Keycloak OIDC bearer tokens; the API stores worker profiles keyed by the verified token subject.
- Local infrastructure: Docker Compose starts MySQL and a development-only Keycloak realm.
- UI: to be shaped with the product vision; framework, platform, and visual style are undecided.

## Build and test

- `mvn test` runs the default JUnit test suite.
- MySQL persistence tests use Testcontainers and are skipped when Docker is unavailable.
- `mvn -Pkarate test` starts the real API in-process with an in-memory H2 database and test-only mock bearer tokens, so the feature suite runs without Docker, MySQL, Keycloak, or a separately started API.
- For manual development against MySQL and Keycloak, start dependencies with `docker compose up -d mysql keycloak`, wait until ready, then run the API with `mvn spring-boot:run`.

The Karate profile's `worker-one` and `worker-two` bearer tokens are accepted only by test-only security configuration and are not real OIDC credentials. The local Keycloak realm also includes development-only users and passwords. Do not reuse them outside local development. Production OIDC issuer and MySQL credentials must be supplied through environment variables.

## Income tracking API

- `PUT` and `GET /api/v1/me/profile` configure and retrieve the worker's ISO currency and time zone.
- `/api/v1/shifts` supports create, read, update, delete, and date-range listing for manually entered shifts.
- `GET /api/v1/income/summary?from=YYYY-MM-DD&to=YYYY-MM-DD&groupBy=DAY|WEEK|MONTH|YEAR` returns period earnings, hours, recorded distance, and weighted gross-per-hour/km rates. Weeks begin Monday.
- Every route requires a valid Keycloak-issued bearer token. A worker can access only their own profile and shifts.
- A worker's currency cannot change while any shifts exist, so historical totals remain in one currency. Their time zone can be changed.

Karate runner code, feature files, and feature-specific data live under `src/test/karate`. Keep fixtures beside the feature that uses them.

See [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md) for current assumptions and open product decisions, [TASK_TRACKER.md](TASK_TRACKER.md) for planned work, and [AGENTS.md](AGENTS.md) for repository working rules.

## Future planning questions

As the vision takes shape, capture decisions about:

1. **Users and jobs:** who the app serves, where they work, and the work patterns it needs to support.
2. **Earnings projection:** what inputs affect a projection, how it is calculated, and how uncertainty is shown.
3. **Finance scope:** which income, costs, taxes, savings, or cash-flow needs belong in the first release.
4. **Data and privacy:** what is entered or imported, where it comes from, and what must be protected.
5. **Experience:** primary screens, daily workflow, accessibility, and visual direction.
6. **Release shape:** first useful version, integrations, and what can wait.

## Decisions log

| Topic | Current direction | Status |
| --- | --- | --- |
| Backend | Java / Spring Boot | Starting point |
| Database | MySQL | Initial choice; keep persistence replaceable |
| UI | Not chosen | Awaiting product vision |

