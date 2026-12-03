# Karate suite layout

Put the JUnit runner under `java/`, and Karate features and their supporting data under `resources/`. Group tests by user capability or API workflow. Keep feature-specific fixtures in a sibling directory so the feature and its data stay together.

Example once product flows are defined:

```text
src/test/karate/
  java/com/takehome/karate/KarateTest.java
  resources/features/earning-projection/
    earning-projection.feature
    data/
      typical-day.json
```

Run with `mvn -Pkarate test`. The profile adds this folder as a test source/resource only when requested.
