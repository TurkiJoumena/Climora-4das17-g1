import { DecimalPipe } from '@angular/common';
import { HttpClient } from '@angular/common/http';
import { Component, computed, inject } from '@angular/core';
import { toObservable, toSignal } from '@angular/core/rxjs-interop';
import { catchError, forkJoin, of, switchMap } from 'rxjs';

import { Icone } from '@shared/ui/icone/icone';
import { VilleChoisie } from '../../../ms5-previsions/ville-choisie';

interface Mesure {
  temperature: number;
  humidite: number;
  vitesseVent: number;
  condition: string;
}

const CONDITIONS: Record<string, { libelle: string; icone: string }> = {
  ENSOLEILLE: { libelle: 'Ensoleillé', icone: 'soleil' },
  NUAGEUX: { libelle: 'Nuageux', icone: 'nuage' },
  PLUVIEUX: { libelle: 'Pluvieux', icone: 'pluie' },
  ORAGEUX: { libelle: 'Orageux', icone: 'pluie' },
  NEIGEUX: { libelle: 'Neigeux', icone: 'nuage' },
  BROUILLARD: { libelle: 'Brouillard', icone: 'brouillard' },
  VENTEUX: { libelle: 'Venteux', icone: 'vent' },
};

// bloc principal de la page d'accueil, en forme d'arche : derniere mesure de MS3 pour la ville choisie
@Component({
  selector: 'app-bloc-meteo-actuelle',
  imports: [Icone, DecimalPipe],
  templateUrl: './bloc-meteo-actuelle.html',
  styleUrl: './bloc-meteo-actuelle.scss',
})
export class BlocMeteoActuelle {
  private readonly http = inject(HttpClient);

  // la ville suit celle choisie dans le bloc des previsions
  private readonly donnees = toSignal(
    toObservable(inject(VilleChoisie).id).pipe(
      switchMap((id) =>
        forkJoin({
          ville: this.http.get<{ name: string }>(`/api/villes/${id}`).pipe(catchError(() => of(null))),
          mesure: this.http.get<Mesure>(`/api/meteo/villes/${id}/actuelle`).pipe(catchError(() => of(null))),
        }),
      ),
    ),
  );

  protected readonly ville = computed(() => this.donnees()?.ville?.name ?? '');
  protected readonly mesure = computed(() => this.donnees()?.mesure ?? null);
  protected readonly condition = computed(() => CONDITIONS[this.mesure()?.condition ?? ''] ?? null);
}
