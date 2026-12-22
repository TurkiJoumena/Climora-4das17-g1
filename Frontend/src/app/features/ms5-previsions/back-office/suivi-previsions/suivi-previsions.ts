import { Component, inject, signal } from '@angular/core';
import { catchError, forkJoin, map, of, switchMap } from 'rxjs';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { ApiErreur } from '../../../../core/api/api-erreur';
import { ToastService } from '../../../../core/toasts/toast.service';
import { Prevision, PrevisionsService, Ville } from '../../previsions.service';
import { enErreur, heureLocale } from '../../previsions.utils';

interface Ligne {
  ville: Ville;
  prevision: Prevision | null;
  enCours: boolean;
}

// le scheduler tourne toutes les 6 h : au-dela de 12 h, quelque chose ne va pas
const LIMITE_MS = 12 * 60 * 60 * 1000;

@Component({
  selector: 'app-suivi-previsions',
  imports: [EnTetePage, AlerteErreur, Icone],
  templateUrl: './suivi-previsions.html',
})
export class SuiviPrevisions {
  private readonly api = inject(PrevisionsService);
  private readonly toasts = inject(ToastService);

  protected readonly lignes = signal<Ligne[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly toutEnCours = signal(false);
  protected readonly heureLocale = heureLocale;

  constructor() {
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.api
      .villes()
      .pipe(
        switchMap((villes) =>
          villes.length === 0
            ? of([] as Ligne[])
            : forkJoin(
              villes.map((ville) =>
                this.api.parVille(ville.id).pipe(
                  map((prevision): Ligne => ({ ville, prevision, enCours: false })),
                  // 404 = pas encore de prevision pour cette ville
                  catchError(() => of<Ligne>({ ville, prevision: null, enCours: false })),
                ),
              ),
            ),
        ),
      )
      .subscribe({
        next: (lignes) => {
          this.lignes.set(lignes);
          this.chargement.set(false);
        },
        error: (e) => {
          this.erreur.set(enErreur(e));
          this.chargement.set(false);
        },
      });
  }

  protected ancienne(p: Prevision): boolean {
    return Date.now() - new Date(p.dateGeneration).getTime() > LIMITE_MS;
  }

  protected actualiser(ligne: Ligne): void {
    const id = ligne.ville.id;
    this.maj(id, { enCours: true });
    this.api
      .actualiser(id)
      .pipe(switchMap(() => this.api.parVille(id)))
      .subscribe({
        next: (prevision) => {
          this.maj(id, { prevision, enCours: false });
          this.toasts.succes(`Prévisions de ${ligne.ville.name} actualisées.`);
        },
        error: (e) => {
          this.maj(id, { enCours: false });
          this.toasts.erreur(enErreur(e).message);
        },
      });
  }

  protected toutActualiser(): void {
    this.toutEnCours.set(true);
    this.api.actualiser().subscribe({
      next: () => {
        this.toutEnCours.set(false);
        this.toasts.succes('Actualisation lancée pour toutes les villes connues.');
        this.charger();
      },
      error: (e) => {
        this.toutEnCours.set(false);
        this.toasts.erreur(enErreur(e).message);
      },
    });
  }

  protected supprimer(ligne: Ligne): void {
    if (!ligne.prevision) {
      return;
    }
    if (!globalThis.confirm(`Supprimer les prévisions de ${ligne.ville.name} ?`)) {
      return;
    }
    const id = ligne.ville.id;
    this.maj(id, { enCours: true });
    this.api.supprimer(ligne.prevision.id).subscribe({
      next: () => {
        this.maj(id, { prevision: null, enCours: false });
        this.toasts.succes(`Prévisions de ${ligne.ville.name} supprimées.`);
      },
      error: (e) => {
        this.maj(id, { enCours: false });
        this.toasts.erreur(enErreur(e).message);
      },
    });
  }

  private maj(villeId: number, changes: Partial<Ligne>): void {
    this.lignes.update((ls) => ls.map((l) => (l.ville.id === villeId ? { ...l, ...changes } : l)));
  }
}
