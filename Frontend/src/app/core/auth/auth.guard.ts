import { CanActivateChildFn, CanActivateFn } from '@angular/router';
import { createAuthGuard } from 'keycloak-angular';

// Exige une session Keycloak valide, sans imposer de rôle particulier.
async function verifierConnexion(
  state: { url: string },
  authenticated: boolean,
  keycloak: { login: (options: { redirectUri: string }) => Promise<void> },
): Promise<boolean> {
  if (authenticated) {
    return true;
  }

  await keycloak.login({ redirectUri: window.location.origin + state.url });
  return false;
}

export const authGuard = createAuthGuard<CanActivateFn>(
  async (_route, state, { authenticated, keycloak }) =>
    verifierConnexion(state, authenticated, keycloak),
);

export const authChildGuard = createAuthGuard<CanActivateChildFn>(
  async (_route, state, { authenticated, keycloak }) =>
    verifierConnexion(state, authenticated, keycloak),
);
