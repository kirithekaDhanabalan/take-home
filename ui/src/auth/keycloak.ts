import Keycloak from 'keycloak-js'

export const keycloak = new Keycloak({
  url: import.meta.env.VITE_KEYCLOAK_URL || 'http://localhost:8081',
  realm: import.meta.env.VITE_KEYCLOAK_REALM || 'take-home',
  clientId: import.meta.env.VITE_KEYCLOAK_CLIENT_ID || 'take-home-ui',
})

let initialization: Promise<boolean> | undefined

export function initializeKeycloak() {
  initialization ??= keycloak.init({ onLoad: 'check-sso', pkceMethod: 'S256', checkLoginIframe: false })
  return initialization
}
