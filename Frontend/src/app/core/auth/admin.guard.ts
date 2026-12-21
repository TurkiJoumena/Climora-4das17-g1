import { inject } from '@angular/core';
import { CanActivateFn, Router } from '@angular/router';
import { createAuthGuard } from 'keycloak-angular';

import { ToastService } from '../toasts/toast.service';

// administration : connexion obligatoire et role ADMIN du realm
export const adminGuard = createAuthGuard<CanActivateFn>(
  async (_route, state, { authenticated, grantedRoles, keycloak }) => {
    const router = inject(Router);
    const toasts = inject(ToastService);

    if (!authenticated) {
      await keycloak.login({ redirectUri: window.location.origin + state.url });
      return false;
    }
    if (grantedRoles.realmRoles.includes('ADMIN')) {
      return true;
    }
    toasts.erreur("L'administration est réservée aux administrateurs.");
    return router.createUrlTree(['/']);
  },
);
