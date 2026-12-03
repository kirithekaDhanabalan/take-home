# Repository working rules

- Keep `PROJECT_CONTEXT.md` current when architecture, product assumptions, stack choices, or important design decisions change.
- Keep `TASK_TRACKER.md` current when planned work is added, completed, deferred, or re-scoped.
- Update `README.md` when setup instructions, the project entry point, or contributor workflows change.
- For a change that affects more than one of these areas, update all relevant documents in the same change.
- Write focused JUnit tests for Java behavior as production code is added or changed.
- Add Karate API or end-to-end checks for user-facing behavior as endpoints and flows are defined. Keep Karate tests feature-oriented: one feature file per product capability or API workflow, with related fixtures/data next to that feature under `src/test/karate`.
- Run the relevant Maven test command after implementation when asked to verify, or when the task itself requires verification. The default test suite is JUnit; Karate runs with `-Pkarate`.
- Avoid guessing product requirements. Record open questions in `PROJECT_CONTEXT.md` or `TASK_TRACKER.md` until the product vision answers them.
