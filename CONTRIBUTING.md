# Contributing

Thanks for contributing. Keep changes small, testable, and aligned with the product decisions in [PROJECT_CONTEXT.md](PROJECT_CONTEXT.md) and [TASK_TRACKER.md](TASK_TRACKER.md).

## Before changing code

- Read [AGENTS.md](AGENTS.md), this guide, and the relevant sections of [ARCHITECTURE.md](ARCHITECTURE.md).
- Check whether the feature is implemented, planned, or still an open product decision. Record unresolved requirements instead of guessing.
- Keep worker data scoped to the authenticated OIDC subject.

## Local setup

Follow the [README local setup](README.md#run-locally) to start MySQL and Keycloak. The development realm credentials are local-only and must not be reused outside development.

The React web UI lives in `ui/` and uses npm. Follow [ui/README.md](ui/README.md) for browser client configuration and the local frontend commands.

## Code and data changes

- Keep domain calculations independent of Spring MVC, JPA entities, and MySQL-specific code. Put persistence behavior behind application ports and adapters.
- Add a new Flyway migration for schema changes; do not edit an already-applied migration.
- Keep API validation at the HTTP boundary and protect the same invariants in the domain where they affect business calculations.
- Use `BigDecimal` for money and preserve the documented date, currency, and rate semantics.
- Treat the `karate` profile's mock bearer tokens and H2 database as test-only. Production authentication remains Keycloak OIDC.
- Keep UI labels person-first and format amounts from the saved profile currency. Do not store access tokens in local storage.
- Responsive behavior is required for every UI change. Check narrow phone, tablet, laptop, and wide desktop layouts and current Chrome, Firefox, Safari, and Edge.

## Tests

- Add focused JUnit tests for changed domain and application behavior.
- Add or update feature-oriented Karate tests for API behavior. Keep each feature and its specific fixtures together under `src/test/karate/resources/features/`.
- Run the relevant checks before submitting:

  ```sh
  mvn test
  mvn -Pkarate test
  ```

- For frontend changes, also run:

  ```sh
  cd ui
  npm run build
  npm run lint
  ```

- MySQL Testcontainers tests require Docker. The Karate profile uses H2 and mock tokens and does not validate real Keycloak signatures.

## Documentation and review

- Update `PROJECT_CONTEXT.md` when architecture or product decisions change.
- Update `TASK_TRACKER.md` when work is added, completed, deferred, or re-scoped.
- Update the README when local setup, entry points, or common workflows change; update `ARCHITECTURE.md` when component boundaries or data flow change.
- In a pull request, summarize behavior changes, note any migration/configuration needs, and report the test commands and results.
