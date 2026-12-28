import { Injectable, computed, effect, inject } from '@angular/core';
import { Router } from '@angular/router';
import { KEYCLOAK_EVENT_SIGNAL } from 'keycloak-angular';
import Keycloak from 'keycloak-js';

const CLE_REDIRECTION = 'climora.redirection-admin';

function lireDrapeau(): boolean {
  try {
    return sessionStorage.getItem(CLE_REDIRECTION) === '1';
  } catch {
    return false;
  }
}

function poserDrapeau(valeur: boolean): void {
  try {
    if (valeur) {
      sessionStorage.setItem(CLE_REDIRECTION, '1');
    } else {
      sessionStorage.removeItem(CLE_REDIRECTION);
    }
  } catch {
    // stockage indisponible : pas de redirection automatique
  }
}

// etat de connexion lu dans keycloak, recalcule a chaque evenement (connexion, deconnexion, jeton rafraichi)
@Injectable({ providedIn: 'root' })
export class Session {
  private readonly keycloak = inject(Keycloak);
  private readonly evenement = inject(KEYCLOAK_EVENT_SIGNAL);
  private readonly router = inject(Router);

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

  constructor() {
    // apres un clic sur "Se connecter" : un admin arrive dans l'administration, un utilisateur reste sur le site
    effect(() => {
      if (!this.connecte() || !lireDrapeau()) {
        return;
      }
      poserDrapeau(false);
      if (this.estAdmin()) {
        void this.router.navigateByUrl('/admin');
      }
    });
  }

  seConnecter(): void {
    poserDrapeau(true);
    void this.keycloak.login();
  }

  // formulaire d'inscription de keycloak : le nouveau compte revient connecte sur le site
  sInscrire(): void {
    void this.keycloak.register();
  }

  seDeconnecter(): void {
    void this.keycloak.logout({ redirectUri: window.location.origin });
  }
}
