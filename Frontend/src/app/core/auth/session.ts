import { Injectable, computed, inject } from '@angular/core';
import { KEYCLOAK_EVENT_SIGNAL } from 'keycloak-angular';
import Keycloak from 'keycloak-js';

// etat de connexion lu dans keycloak, recalcule a chaque evenement (connexion, deconnexion, jeton rafraichi)
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly keycloak = inject(Keycloak);
  private readonly evenement = inject(KEYCLOAK_EVENT_SIGNAL);

  readonly connecte = computed(() => {
    this.evenement();
    return this.keycloak.authenticated ?? false;
  });
  readonly identifiant = computed(() => {
    this.evenement();
    return this.keycloak.subject ?? null;
  });

  readonly nom = computed(() => {
    this.evenement();
    const jeton = this.keycloak.tokenParsed;
    return jeton?.['name'] ?? jeton?.['preferred_username'] ?? '';
  });

  readonly estAdmin = computed(() => {
    this.evenement();
    return this.keycloak.hasRealmRole('ADMIN');
  });

  seConnecter(): void {
    void this.keycloak.login();
  }

  seDeconnecter(): void {
    void this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
