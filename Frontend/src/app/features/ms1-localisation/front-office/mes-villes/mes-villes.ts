import { Component, effect, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { Session } from '@core/auth/session';
import { ToastService } from '@core/toasts/toast.service';
import { versApiErreur } from '@core/api/api-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

import { Ms1Service, Ville, Favori } from '../../services/ms1.service';

@Component({
  selector: 'app-mes-villes',
  imports: [FormsModule, EnTetePage],
  templateUrl: './mes-villes.html',
})
export class MesVilles {
  private readonly ms1Service = inject(Ms1Service);
  private readonly toast = inject(ToastService);

  readonly session = inject(Session);

  nomRecherche = '';

  readonly resultats = signal<Ville[]>([]);
  readonly favoris = signal<Favori[]>([]);

  readonly rechercheEffectuee = signal(false);
  readonly chargementRecherche = signal(false);
  readonly chargementFavoris = signal(false);

  readonly erreurRecherche = signal<string | null>(null);
  readonly erreurFavoris = signal<string | null>(null);

  private readonly suivreSession = effect(() => {
    const connecte = this.session.connecte();
    const identifiant = this.session.identifiant();

    if (connecte && identifiant) {
      this.chargerFavoris();
    } else {
      this.favoris.set([]);
      this.erreurFavoris.set(null);
      this.chargementFavoris.set(false);
    }
  });

  rechercher(): void {
    const nom = this.nomRecherche.trim();

    if (!nom) {
      this.erreurRecherche.set('Saisissez le nom d’une ville.');
      this.resultats.set([]);
      this.rechercheEffectuee.set(false);
      return;
    }

    this.chargementRecherche.set(true);
    this.erreurRecherche.set(null);
    this.rechercheEffectuee.set(true);

    this.ms1Service.rechercherVilles(nom).subscribe({
      next: (villes) => {
        this.resultats.set(villes);
        this.chargementRecherche.set(false);
      },
      error: (erreur) => {
        this.erreurRecherche.set(versApiErreur(erreur).message);
        this.chargementRecherche.set(false);
      },
    });
  }

  chargerFavoris(): void {
    if (!this.session.connecte()) {
      return;
    }

    this.chargementFavoris.set(true);
    this.erreurFavoris.set(null);

    this.ms1Service.obtenirFavoris().subscribe({
      next: (favoris) => {
        this.favoris.set(favoris);
        this.chargementFavoris.set(false);
      },
      error: (erreur) => {
        this.erreurFavoris.set(versApiErreur(erreur).message);
        this.chargementFavoris.set(false);
      },
    });
  }

  estDejaFavorite(villeId: number): boolean {
    return this.favoris().some((favori) => favori.city.id === villeId);
  }

  ajouterAuxFavoris(ville: Ville): void {
    if (!this.session.connecte()) {
      this.session.seConnecter();
      return;
    }

    this.ms1Service.ajouterFavori(ville.id).subscribe({
      next: (favori) => {
        this.favoris.update((liste) => [favori, ...liste]);
        this.toast.succes(`${ville.name} a été ajoutée à vos villes suivies.`);
      },
      error: (erreur) => {
        this.toast.erreur(versApiErreur(erreur).message);
      },
    });
  }

  retirerFavori(favori: Favori): void {
    this.ms1Service.supprimerFavori(favori.id).subscribe({
      next: () => {
        this.favoris.update((liste) =>
          liste.filter((element) => element.id !== favori.id),
        );

        this.toast.succes(`${favori.city.name} a été retirée de vos villes suivies.`);
      },
      error: (erreur) => {
        this.toast.erreur(versApiErreur(erreur).message);
      },
    });
  }
}
