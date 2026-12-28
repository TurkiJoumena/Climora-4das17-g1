import { Component, effect, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Session } from '@core/auth/session';
import { versApiErreur } from '@core/api/api-erreur';

import { Ms1Service, Ville } from '../../services/ms1.service';

@Component({
  selector: 'app-bloc-villes-suivies',
  imports: [RouterLink],
  templateUrl: './bloc-villes-suivies.html',
  styles: [`
    .villes-suivies__liste {
      display: flex;
      flex-wrap: wrap;
      gap: 0.6rem;
      list-style: none;
      padding: 0;
      margin: 1rem 0;
    }

    .villes-suivies__pastille {
      display: inline-block;
      padding: 0.45rem 0.85rem;
      border-radius: 2rem;
      background: var(--couleur-surface-secondaire, #edf3f0);
      color: var(--couleur-texte, #263b35);
      font-weight: 500;
    }
  `],
})
export class BlocVillesSuivies {
  private readonly ms1Service = inject(Ms1Service);

  readonly session = inject(Session);

  readonly villes = signal<Ville[]>([]);
  readonly chargement = signal(false);
  readonly erreur = signal<string | null>(null);

  // Recharge les villes suivies lorsque la connexion Keycloak change.
  private readonly suiviConnexion = effect(() => {
    if (this.session.connecte()) {
      this.chargerVilles();
    } else {
      this.villes.set([]);
      this.erreur.set(null);
      this.chargement.set(false);
    }
  });

  private chargerVilles(): void {
    this.chargement.set(true);
    this.erreur.set(null);

    this.ms1Service.obtenirVillesSuivies().subscribe({
      next: (villes) => {
        this.villes.set(villes);
        this.chargement.set(false);
      },
      error: (erreur) => {
        this.erreur.set(versApiErreur(erreur).message);
        this.chargement.set(false);
      },
    });
  }
}
