import { EnvironmentProviders } from '@angular/core';
import {
  INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
  IncludeBearerTokenCondition,
  createInterceptorCondition,
  provideKeycloak,
} from 'keycloak-angular';

// keycloak de l'equipe : realm climora sur le port 8180, client public climora-front (pkce)
export function provideAuthentification(): EnvironmentProviders {
  return provideKeycloak({
    config: {
      url: 'http://localhost:8180',
      realm: 'climora',
      clientId: 'climora-front',
    },
    initOptions: {
      // regarde sans bloquer si l'utilisateur est deja connecte, un visiteur peut naviguer sans compte
      onLoad: 'check-sso',
      silentCheckSsoRedirectUri: `${window.location.origin}/silent-check-sso.html`,
      pkceMethod: 'S256',
      checkLoginIframe: false,
    },
    providers: [
      {
        // le jeton est ajoute seulement aux appels vers notre api
        provide: INCLUDE_BEARER_TOKEN_INTERCEPTOR_CONFIG,
        useValue: [
          createInterceptorCondition<IncludeBearerTokenCondition>({
            urlPattern: /^\/api(\/.*)?$/i,
          }),
        ],
      },
    ],
  });
}
