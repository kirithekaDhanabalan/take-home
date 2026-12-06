# Architecture

## Scope

The current product includes a React/TypeScript/Vite web UI and a Spring Boot REST API that records shift income and returns calendar-period summaries. Keycloak provides OIDC authentication and MySQL provides persistence. Multi-role work profiles are planned but are not implemented yet; see [TASK_TRACKER.md](TASK_TRACKER.md).

## Components

| Area | Responsibility |
| --- | --- |
| `adapter/security` | Validate bearer tokens against the configured OIDC issuer. |
| `adapter/web` | REST routes, request validation, response DTOs, and API error mapping. |
| `application` | Profile, shift, and summary use cases; resolve the authenticated subject and enforce worker ownership. |
| `application/port` | Persistence interfaces used by application services. |
| `domain` | Worker profiles, shifts, gross-earnings calculations, period groupings, and summary values. |
| `adapter/persistence` | JPA entities, Spring Data repositories, and adapters that map between persistence and domain types. |
| Flyway migrations | Create and evolve the MySQL schema. |
| `ui/` | Responsive income dashboard, profile setup, shift form/table, OIDC login, and charting. It talks to the API over bearer-authenticated requests. |

The domain and application layers do not depend on JPA entities. MySQL/JPA is the only production persistence adapter today; a future database change would still need a new adapter and may require data-model changes.

## Income data flow

```mermaid
flowchart LR
    Worker[Worker] --> BrowserUI[React web UI]
    BrowserUI <-->|Authorization Code + PKCE| Keycloak[Keycloak OIDC]
    BrowserUI -->|Bearer token and API request| Security[Spring Security]
    Security --> ProfileApi[Profile controller]
    Security --> ShiftApi[Shift controller]
    Security --> SummaryApi[Summary controller]

    ProfileApi --> ProfileService[Worker profile service]
    ProfileService --> ProfilePort[Worker profile repository port]

    ShiftApi --> ShiftService[Income shift service]
    ShiftService -->|Resolve token subject to worker| ProfilePort
    ShiftService -->|Validate shift and calculate gross| ShiftPort[Income shift repository port]

    SummaryApi --> SummaryService[Income summary service]
    SummaryService -->|Resolve token subject| ProfilePort
    SummaryService -->|Fetch owned shifts in date range| ShiftPort
    SummaryService -->|Group periods and calculate totals and rates| SummaryResponse[Summary response]

    ProfilePort --> ProfileAdapter[JPA profile adapter]
    ShiftPort --> ShiftAdapter[JPA shift adapter]
    ProfileAdapter --> MySQL[(MySQL)]
    ShiftAdapter --> MySQL
    ProfileService --> ProfileApi
    ShiftService --> ShiftApi
    SummaryResponse --> SummaryApi
    ProfileApi --> BrowserUI
    ShiftApi --> BrowserUI
    SummaryApi --> BrowserUI
```

## Current income rules

- A request's verified OIDC `sub` identifies the worker profile. Repository queries for shifts always include that profile ID; another worker's shift is returned as not found.
- A shift stores its reporting date, optional start/end times, positive duration, optional work distance and platform label, and base earnings, incentives, and bonuses. If end time is earlier than start time, it is on the next day. The API rounds the computed duration to three decimal hours and caps it at 24 hours. Legacy API clients may continue to submit worked hours without times.
- Gross earnings are the sum of base earnings, incentives, and bonuses; the API rejects a shift above 100,000 profile-currency units.
- Summary date ranges are inclusive. Weekly buckets start Monday; empty buckets have zero totals and null rates.
- Gross-per-hour is gross divided by recorded hours. Gross-per-kilometre uses only shifts with distance recorded in both the numerator and denominator. Rates are rounded to four decimal places and are null when the denominator is zero or missing.
- One currency is stored per worker. It cannot be changed while shifts exist; the time zone can be changed.

## Local and test environments

- `docker compose` runs MySQL and a development Keycloak realm for manual local use. Flyway applies the MySQL migration at API startup; Hibernate validates the resulting schema.
- `ui/` is run with `npm ci && npm run dev`; Vite proxies `/api` to the API on port 8080. The browser uses the development `take-home-ui` Keycloak client with PKCE. Production UI hosting and API routing remain deployment decisions.
- The current realm JSON adds `take-home-ui` for new imports. An existing Keycloak realm may need the client added through the admin console.
- `mvn test` runs JUnit tests. MySQL persistence tests use Testcontainers and require Docker.
- `mvn -Pkarate test` starts the actual API in-process on a random port, uses an H2-specific Flyway migration, and replaces OIDC validation with test-only deterministic tokens. It exercises API behavior and worker scoping, not Keycloak token signature validation.
