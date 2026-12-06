# Project context

## Product

An app for gig workers focused on their finances and projected daily earnings. The first workflow tracks actual shift income and historical summaries; projection details and workflows beyond this foundation remain open.

## Technology direction

- Repository and project identity: `take-home` (`com.takehome` Java package and Maven coordinates `com.takehome:take-home`).
- Java and Spring Boot for the backend.
- MySQL as the initial database.
- The database may change to another relational or NoSQL database. Keep domain rules independent of persistence technology; use repository boundaries and avoid leaking vendor-specific assumptions into business logic.
- A responsive income tracking web UI is under implementation in `ui/` with React, TypeScript, and Vite. It uses the “City Motion” palette (mint-white, deep ink, lively teal, tangerine), self-hosted Inter/Manrope fonts, and Keycloak Authorization Code + PKCE through a dedicated browser client. Responsive behavior across phone through wide desktop sizes and common browsers is required for every UI change. A dedicated mobile app is later scope.
- Future UI roadmap: support both light and dark themes, multiple interface languages, and a dedicated mobile app after the first responsive web UI. These are later project updates, not requirements for the current UI implementation.
- Maven is the build tool.
- JUnit is the default Java test framework. Karate is available through the `karate` Maven profile for feature-oriented API/flow tests.
- Authentication uses Keycloak OIDC bearer tokens; API data is scoped to the token subject through an internal worker profile.
- Flyway owns schema migrations. MySQL/JPA are the first persistence adapter; domain objects and application ports remain independent of JPA entities.
- Local MySQL and Keycloak run through Docker Compose. Realm users and credentials are development-only.
- The Karate profile starts an in-process API with H2 and accepts only deterministic test worker tokens; it tests API behavior and ownership rules, not Keycloak token signature validation.

## Income tracking foundation

- Actual earnings are recorded manually per shift. Each shift has a worker-selected reporting date, start and end time, computed positive duration, optional distance in kilometres and platform, and base earnings, incentives, and bonuses. When end time is earlier than start time, it belongs to the following day. Duration is rounded to three decimal hours and capped at 24 hours per shift.
- Gross earnings are the sum of base earnings, incentives, and bonuses. Amounts are non-negative decimal values in the worker's profile currency.
- Gross earnings are capped at 100,000 profile-currency units per shift (₹1,00,000 for INR). UI validation is backed by API validation.
- Calendar summaries support day, Monday-start week, month, and year groupings over inclusive date ranges. Empty buckets have zero totals and no calculated rates.
- Gross-per-hour is total gross divided by total hours. Gross-per-kilometre uses only shifts with distance recorded in both numerator and denominator. Rates are null when no valid denominator exists.
- A worker's currency cannot change while any shifts exist, preventing mixed-currency summaries; it can be changed after all shifts are deleted. Their time zone remains editable.
- The first UI displays historical summaries and a chart using the current API. Projection logic remains later work.

## Multi-role worker direction (planned)

- A worker can have multiple work profiles. Each profile represents one platform plus one work type, such as food delivery, cab/passenger driving, or bike taxi. The work-type catalog will include standard categories plus an `Other` option with a custom label; the exact categories remain to be finalized.
- Each shift will belong to one work profile and may record a vehicle type and optional nickname for that shift, rather than requiring a registered vehicle account.
- Shift entry will remain totals-based: the worker chooses the reporting date and enters that profile's online/available hours, app-reported work kilometres, and earnings. Completed trip/order count is optional.
- Gross earnings will include base earnings, incentives, bonuses, and tips as separate components. Cash versus app-reported earnings, completed-unit rate metrics, vehicle-level summaries, payout dates, platform fees/adjustments, cancellations, reimbursements, and operating costs are not yet defined.
- Analytics should show both worker-wide totals and breakdowns by work profile/platform. Profile hours can overlap across apps, so combined hours may double-count elapsed time and must be labeled as summed app availability, not unique clock time.
- Payout/settlement tracking, expense and net-income analysis, imports, projection logic, and chart UI are later scope.

## Product decisions still open

- Target markets and supported currencies. INR is the first-run UI default; worker profiles currently accept ISO currency codes.
- Inputs, method, and confidence/range shown for daily earning projections.
- Treatment of cash versus app-reported income, platform fees, adjustments, cancellations, reimbursements, and settlement timing.
- Whether to calculate gross per completed trip/order and add vehicle-level summaries.
- Platform imports, production privacy, and retention requirements.
- Whether/when to add tax, savings, and broader cash-flow features beyond later expense/net-income tracking.
- Remaining user workflows outside the first shift income tracker.

Update this file when the product owner resolves an open decision or the architecture changes.
