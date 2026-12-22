import { Injectable, computed, inject, signal } from '@angular/core';
import { toObservable } from '@angular/core/rxjs-interop';
import { catchError, of, switchMap, tap } from 'rxjs';

import { ApiErreur } from '../../core/api/api-erreur';
import { Prevision, PrevisionsService } from './previsions.service';
import { aujourdhuiIso, enErreur } from './previsions.utils';
import { VilleChoisie } from './ville-choisie';

@Injectable({ providedIn: 'root' })
export class PrevisionCourante {
  private readonly api = inject(PrevisionsService);
  private readonly ville = inject(VilleChoisie);
  private readonly recharge = signal(0);

  readonly prevision = signal<Prevision | null>(null);
  readonly chargement = signal(true);
  readonly absente = signal(false);
  readonly erreur = signal<ApiErreur | null>(null);

  readonly aujourdhui = computed(() => {
    const p = this.prevision();
    return p ? (p.jours.find((j) => j.date === aujourdhuiIso()) ?? p.jours[0] ?? null) : null;
  });

  constructor() {
    toObservable(computed(() => [this.ville.id(), this.recharge()] as const))
      .pipe(
        tap(() => {
          this.chargement.set(true);
          this.absente.set(false);
          this.erreur.set(null);
        }),
        switchMap(([id]) =>
          this.api.parVille(id).pipe(
            catchError((e) => {
              const err = enErreur(e);
              if (err.statut === 404) {
                this.absente.set(true);
              } else {
                this.erreur.set(err);
              }
              return of(null);
            }),
          ),
        ),
      )
      .subscribe((p) => {
        this.prevision.set(p);
        this.chargement.set(false);
      });
  }

  recharger(): void {
    this.recharge.update((n) => n + 1);
  }
}
