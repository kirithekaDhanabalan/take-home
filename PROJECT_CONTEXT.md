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

## Product decisions still open

- Target worker types, markets, and currencies.
- Inputs, method, and confidence/range shown for daily earning projections.
- Finance features in the first release.
- Data entry/import methods, authentication, privacy, and retention requirements.
- Main user workflows, UI platform, and visual direction.

Update this file when the product owner resolves an open decision or the architecture changes.
