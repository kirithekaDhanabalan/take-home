# Task tracker

## Planning

- [ ] Capture the product vision, target users, and first UI release scope.
- [ ] Define the daily earnings projection inputs, calculation, and uncertainty presentation.
- [x] Identify the initial income entry and historical summary workflow.
- [x] Define multi-role work profiles as platform plus work type, with optional vehicle details recorded per shift.
- [x] Define shift-level actual gross earnings: base, incentives, bonuses, and tips; online/available hours and app-reported work kilometres per profile; optional completed trips/orders; worker-selected reporting date.
- [x] Require both combined and per-profile/platform income summaries; document that combined app-hours may double-count overlapping availability.
- [x] Keep payouts, operating costs, and net-income accounting outside the initial income-tracking release.
- [ ] Finalize the standard work-type categories and the `Other`/custom-label behavior.
- [ ] Decide whether optional completed trips/orders should drive gross-per-unit metrics and whether summaries need vehicle-level breakdowns.
- [ ] Decide how to handle cash versus app-reported earnings, platform fees, cancellations, reimbursements, and other adjustments.
- [x] Choose the first responsive web UI scope and review the income tracking dashboard wireframe and visual direction in `UI_PLAN.md`.
- [x] Require responsive layouts across screen sizes and common browsers from day one and for every UI change.
- [x] Select React + TypeScript + Vite with npm and a dedicated Keycloak browser client using Authorization Code + PKCE.
- [x] Create a standalone clickable HTML prototype with sample data for review before selecting a frontend framework.
- [ ] Decide production privacy and data retention requirements.
- [ ] Later: add a dark theme alongside the initial light theme.
- [ ] Later: plan and implement localized interface text for multiple languages.
- [ ] Later: plan a mobile app UI and adapt the API/client experience for mobile needs.

## Foundation

- [x] Align repository and code identifiers with the `take-home` project name.
- [x] Record Java/Spring Boot and MySQL as the initial technology direction.
- [x] Establish repository documentation upkeep rules.
- [x] Set JUnit as the default Java test convention and Karate as an opt-in Maven profile.
- [x] Add contributor guidance, local run instructions, and an architecture/data-flow reference.
- [x] Implement authenticated worker profiles, shift CRUD, and calendar income summaries.
- [x] Capture shift start/end time, calculate overnight duration at three decimal hour precision, and cap duration at 24 hours.
- [x] Cap per-shift gross earnings at 100,000 profile-currency units in the API and UI.
- [x] Add Flyway schema migration and local MySQL/Keycloak development services.
- [x] Add JUnit unit and MySQL persistence tests plus feature-oriented Karate API tests.
- [x] Implement the responsive income dashboard with profile onboarding, historical summary chart, shift filtering, and shift CRUD against the API.
- [ ] Verify real Keycloak/MySQL sign-in and review the UI across supported browsers and representative screen widths.
- [ ] Add worker work-profile management for platform/work type and link every shift to a profile.
- [ ] Extend shift entry with profile-specific online hours, work kilometres, optional vehicle type/nickname, completed trips/orders, and tips.
- [ ] Add combined and profile/platform-filtered summaries; label combined hours so overlapping app availability is not mistaken for elapsed time.
- [ ] Add JUnit and feature-oriented Karate coverage for multiple profiles, mixed same-day work, optional trip counts, tips, and profile-specific rates.
- [ ] Later: plan payouts/settlements, operating expenses and net income, platform imports, and profile-aware projections.

Update this tracker as work is added, completed, deferred, or re-scoped.
