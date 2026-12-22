import { Component, computed, inject, signal } from '@angular/core';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { ApiErreur } from '../../../../core/api/api-erreur';
import { PrevisionCourante } from '../../prevision-courante';
import { PrevisionsService, Ville } from '../../previsions.service';
import { ICONE, LIBELLE, degres, enErreur, heureLocale, jourCourt, jourLong } from '../../previsions.utils';
import { VilleChoisie } from '../../ville-choisie';

@Component({
  selector: 'app-previsions',
  imports: [EnTetePage, AlerteErreur, Icone],
  templateUrl: './previsions.html',
  styles: `
    .selecteur { max-width: 22rem; margin-bottom: 1.5rem; }
    .jour-btn { all: unset; cursor: pointer; display: block; width: 100%; }
    .jour-btn:focus-visible { outline: 2px solid var(--c-primaire); outline-offset: 2px; }
    tr.ligne--active { background: var(--c-fond-doux, rgba(0, 0, 0, 0.04)); }
    .detail { display: flex; align-items: center; gap: 1.25rem; margin-top: 1.5rem; }
    .detail__temp { font-size: 2.5rem; font-weight: 600; line-height: 1; margin: 0 0 0.25rem; }
    .detail p { margin: 0; }
  `,
})
export class Previsions {
  private readonly api = inject(PrevisionsService);
  private readonly ville = inject(VilleChoisie);

  protected readonly p = inject(PrevisionCourante);
  protected readonly villeId = this.ville.id;
  protected readonly villes = signal<Ville[]>([]);
  protected readonly erreurVilles = signal<ApiErreur | null>(null);
  protected readonly jourChoisi = signal<string | null>(null);

  protected readonly detail = computed(() => {
    const prev = this.p.prevision();
    if (!prev) {
      return null;
    }
    return prev.jours.find((j) => j.date === this.jourChoisi()) ?? this.p.aujourdhui();
  });

  protected readonly ICONE = ICONE;
  protected readonly LIBELLE = LIBELLE;
  protected readonly degres = degres;
  protected readonly jourCourt = jourCourt;
  protected readonly jourLong = jourLong;
  protected readonly heureLocale = heureLocale;

  constructor() {
    this.api.villes().subscribe({
      next: (v) => this.villes.set(v),
      error: (e) => this.erreurVilles.set(enErreur(e)),
    });
  }

  protected choisirVille(valeur: string): void {
    this.ville.choisir(Number(valeur));
    this.jourChoisi.set(null);
  }

  protected choisirJour(date: string): void {
    this.jourChoisi.set(date);
  }
}
