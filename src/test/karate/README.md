# Karate suite layout

Put the JUnit runner under `java/`, shared auth support under `resources/support/`, and Karate features and their supporting data under `resources/features/`. Group tests by user capability or API workflow. Keep feature-specific fixtures in a sibling directory so the feature and its data stay together.

Example once product flows are defined:

```text
src/test/karate/
  java/com/takehome/karate/KarateTest.java
  resources/features/income-summary/
    income-summary.feature
    data/
      summary-shifts.json
  resources/support/
    access-token.feature
```

Run `mvn -Pkarate test` to start the API with an in-memory H2 database and test-only worker tokens. The profile adds this folder as a test source/resource only when requested. The test token decoder is isolated to this profile and does not validate Keycloak JWT signatures; use the Docker Compose Keycloak realm for manual OIDC development.
