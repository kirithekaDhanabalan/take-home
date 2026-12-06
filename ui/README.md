# Take Home web UI

Responsive React + TypeScript + Vite frontend for the shift-income API. The UI uses Keycloak Authorization Code with PKCE, so no browser client secret is needed.

## Run locally

1. Start MySQL, Keycloak, and Spring Boot using the root [README](../README.md#run-locally).
2. Ensure the Keycloak realm has a public `take-home-ui` client with client authentication off, standard flow on, direct access grants and implicit flow off, PKCE method `S256`, redirect URI `http://localhost:5173/*`, and web origin `http://localhost:5173`. The development realm JSON defines this client for new realm imports.
3. Copy `.env.example` to `.env.local` if you need non-default Keycloak settings.
4. Install and run the UI:

   ```sh
   npm ci
   npm run dev
   ```

Open `http://localhost:5173`. Vite proxies `/api` calls to `http://localhost:8080`.

## Commands

```sh
npm run build
npm run lint
```

`npm run build` performs TypeScript checking and creates static files in `dist/`.

The UI is responsive from phone widths through wide desktop layouts. When changing UI code, check narrow and wide breakpoints and current Chrome, Firefox, Safari, and Edge.
