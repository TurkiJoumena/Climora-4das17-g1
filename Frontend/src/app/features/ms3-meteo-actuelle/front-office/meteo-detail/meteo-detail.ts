import { DecimalPipe } from '@angular/common';
import { Component, computed, inject, signal } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, combineLatest, forkJoin, map, of, startWith, switchMap } from 'rxjs';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { ApiErreur } from '../../../../core/api/api-erreur';
import { Session } from '../../../../core/auth/session';
import { enErreur } from '../../../ms5-previsions/previsions.utils';
import { VilleChoisie } from '../../../ms5-previsions/ville-choisie';
import { CONDITIONS, Collecte, MesureMeteo, MeteoService, VilleMeteo } from '../../meteo.service';

interface Etat {
  chargement: boolean;
  erreur: ApiErreur | null;
  actuelle: MesureMeteo | null;
  historique: MesureMeteo[];
}

const EN_CHARGEMENT: Etat = { chargement: true, erreur: null, actuelle: null, historique: [] };

const STATUTS: Record<string, { libelle: string; badge: string }> = {
  TERMINEE: { libelle: 'Relevé à jour', badge: 'badge-succes' },
  ECHEC: { libelle: 'Relevé impossible', badge: 'badge-danger' },
  EN_COURS: { libelle: 'En cours', badge: 'badge-info' },
  EN_ATTENTE: { libelle: 'En attente', badge: 'badge-neutre' },
};

// derniere mesure de la ville choisie, ses derniers releves,
// et pour un utilisateur connecte : un nouveau releve de ses villes suivies
@Component({
  selector: 'app-meteo-detail',
  imports: [EnTetePage, AlerteErreur, Icone, DecimalPipe],
  templateUrl: './meteo-detail.html',
  styles: `
    .selecteur { max-width: 22rem; margin-bottom: 1.5rem; }
    .releve { display: flex; flex-wrap: wrap; align-items: center; gap: 1.5rem 3rem; }
    .releve__principal { display: flex; align-items: center; gap: 1.25rem; }
    .releve p { margin: 0; }
    .releve__temp { font-size: 2.5rem; font-weight: 600; line-height: 1; margin-bottom: 0.25rem !important; }
    .releve__details { display: flex; flex-wrap: wrap; gap: 1rem 2rem; margin: 0; }
    .releve__details dt { font-size: 0.8125rem; color: var(--c-texte-doux); }
    .releve__details dd { margin: 0; font-weight: 600; }
    .bloc > .btn { align-self: flex-start; justify-self: start; }
    .collectes { list-style: none; padding: 0; margin: 1rem 0 0; display: grid; gap: 0.5rem; }
    .collectes li { display: flex; align-items: center; gap: 0.75rem; }
  `,
})
export class MeteoDetail {
  private readonly api = inject(MeteoService);
  private readonly villeChoisie = inject(VilleChoisie);
  protected readonly session = inject(Session);

  protected readonly villeId = this.villeChoisie.id;
  protected readonly villes = signal<VilleMeteo[]>([]);
  protected readonly erreurVilles = signal<ApiErreur | null>(null);

  // relu a chaque changement de ville, et apres une actualisation
  private readonly rechargement = signal(0);
  protected readonly etat = toSignal(
    combineLatest([toObservable(this.villeId), toObservable(this.rechargement)]).pipe(
      switchMap(([id]) =>
        forkJoin({ actuelle: this.api.actuelle(id), historique: this.api.historique(id) }).pipe(
          map(({ actuelle, historique }): Etat => ({ chargement: false, erreur: null, actuelle, historique })),
          catchError((e) => of<Etat>({ chargement: false, erreur: enErreur(e), actuelle: null, historique: [] })),
          startWith(EN_CHARGEMENT),
        ),
      ),
    ),
    { initialValue: EN_CHARGEMENT },
  );

  protected readonly nomVille = computed(() => this.villes().find((v) => v.id === this.villeId())?.name ?? '');

  protected readonly actualisation = signal(false);
  protected readonly collectes = signal<Collecte[] | null>(null);
  protected readonly erreurCollecte = signal<ApiErreur | null>(null);

  constructor() {
    this.api.villes().subscribe({
      next: (v) => this.villes.set(v),
      error: (e) => this.erreurVilles.set(enErreur(e)),
    });
  }

  protected choisirVille(valeur: string): void {
    this.villeChoisie.choisir(Number(valeur));
  }

  protected actualiser(): void {
    this.actualisation.set(true);
    this.erreurCollecte.set(null);
    this.api.collecterSuivies().subscribe({
      next: (liste) => {
        this.collectes.set(liste);
        this.actualisation.set(false);
        this.rechargement.update((n) => n + 1);
      },
      error: (e) => {
        this.erreurCollecte.set(enErreur(e));
        this.actualisation.set(false);
      },
    });
  }

  protected libelle(condition: string): string {
    return CONDITIONS[condition]?.libelle ?? 'Conditions non précisées';
  }

  protected icone(condition: string): string {
    return CONDITIONS[condition]?.icone ?? 'soleil-nuage';
  }

  protected statut(valeur: string): { libelle: string; badge: string } {
    return STATUTS[valeur] ?? STATUTS['EN_ATTENTE'];
  }

  protected heure(iso: string | null): string {
    const date = iso ? new Date(iso) : null;
    return date && !isNaN(date.getTime())
      ? new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' }).format(date)
      : '–';
  }
}
