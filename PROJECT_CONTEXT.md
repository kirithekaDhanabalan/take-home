# Project context

## Product

An app for gig workers focused on their finances and projected daily earnings. Detailed users, workflows, calculations, and UI direction are still to be provided by the product owner.

## Technology direction

- Repository and project identity: `take-home` (`com.takehome` Java package and Maven coordinates `com.takehome:take-home`).
- Java and Spring Boot for the backend.
- MySQL as the initial database.
- The database may change to another relational or NoSQL database. Keep domain rules independent of persistence technology; use repository boundaries and avoid leaking vendor-specific assumptions into business logic.
- A UI is part of the project, but platform, framework, and visual design are undecided.
- Maven is the build tool.
- JUnit is the default Java test framework. Karate is available through the `karate` Maven profile for feature-oriented API/flow tests.
- Authentication uses Keycloak OIDC bearer tokens; API data is scoped to the token subject through an internal worker profile.
- Flyway owns schema migrations. MySQL/JPA are the first persistence adapter; domain objects and application ports remain independent of JPA entities.
- Local MySQL and Keycloak run through Docker Compose. Realm users and credentials are development-only.
- The Karate profile starts an in-process API with H2 and accepts only deterministic test worker tokens; it tests API behavior and ownership rules, not Keycloak token signature validation.

## Income tracking foundation

- Actual earnings are recorded manually per shift. Each shift has work date, positive worked hours, optional distance in kilometres and platform, and base earnings, incentives, and bonuses.
- Gross earnings are the sum of base earnings, incentives, and bonuses. Amounts are non-negative decimal values in the worker's profile currency.
- Calendar summaries support day, Monday-start week, month, and year groupings over inclusive date ranges. Empty buckets have zero totals and no calculated rates.
- Gross-per-hour is total gross divided by total hours. Gross-per-kilometre uses only shifts with distance recorded in both numerator and denominator. Rates are null when no valid denominator exists.
- A worker's currency cannot change while any shifts exist, preventing mixed-currency summaries; it can be changed after all shifts are deleted. Their time zone remains editable.
- The initial API is backend-only. Projection logic and chart UI remain later work.

## Product decisions still open

- Target worker types, markets, and default UI needs.
- Inputs, method, and confidence/range shown for daily earning projections.
- Whether to add expense, tax, savings, or cash-flow tracking beyond income records.
- Platform imports, privacy, and retention requirements.
- Main user workflows, UI platform, and visual direction.

Update this file when the product owner resolves an open decision or the architecture changes.
