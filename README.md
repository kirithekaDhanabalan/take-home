# Gig Worker Finance Planner

A planning space for an app that helps gig workers understand their finances and projected daily earnings. Product features and UI direction are intentionally open while the product vision is being defined.

## Starting technical direction

- Backend: Java with Spring Boot
- Initial database: MySQL
- Persistence design: keep business rules independent of database-specific details, with persistence behind interfaces/adapters so another relational or NoSQL store can be evaluated later.
- Build: Maven; JUnit is the default Java test framework, and Karate is enabled with the `karate` Maven profile.
- UI: to be shaped with the product vision; framework, platform, and visual style are undecided.

## Build and test

- `mvn test` runs the default JUnit test suite.
- `mvn -Pkarate test` also compiles and runs the feature-oriented Karate suite.

Karate runner code, feature files, and feature-specific data live under `src/test/karate`. Keep fixtures beside the feature that uses them.

See [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md) for current assumptions and open product decisions, [TASK_TRACKER.md](TASK_TRACKER.md) for planned work, and [AGENTS.md](AGENTS.md) for repository working rules.

## Planning questions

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

