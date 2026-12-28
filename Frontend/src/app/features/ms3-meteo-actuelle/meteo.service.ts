import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, catchError, map, of, throwError } from 'rxjs';

import { ApiErreur } from '../../core/api/api-erreur';

export interface MesureMeteo {
  nomVille: string;
  temperature: number;
  humidite: number;
  vitesseVent: number;
  pression: number;
  condition: string;
  dateMesure: string | null;
}

export interface Collecte {
  nomVille: string;
  dateCollecte: string | null;
  statut: string;
}

export interface VilleMeteo {
  id: number;
  name: string;
  country: string;
}

// libelle et icone de chaque condition renvoyee par le service meteo
export const CONDITIONS: Record<string, { libelle: string; icone: string }> = {
  ENSOLEILLE: { libelle: 'Ensoleillé', icone: 'soleil' },
  NUAGEUX: { libelle: 'Nuageux', icone: 'nuage' },
  PLUVIEUX: { libelle: 'Pluvieux', icone: 'pluie' },
  ORAGEUX: { libelle: 'Orageux', icone: 'pluie' },
  NEIGEUX: { libelle: 'Neigeux', icone: 'nuage' },
  BROUILLARD: { libelle: 'Brouillard', icone: 'brouillard' },
  VENTEUX: { libelle: 'Venteux', icone: 'vent' },
};

@Injectable({ providedIn: 'root' })
export class MeteoService {
  private readonly http = inject(HttpClient);

  // toutes les villes de ms1 (nom vide)
  villes(): Observable<VilleMeteo[]> {
    return this.http.get<VilleMeteo[]>('/api/villes', { params: { nom: '' } });
  }

  // derniere mesure de la ville, null tant qu'il n'y a pas encore de releve (404)
  actuelle(villeId: number): Observable<MesureMeteo | null> {
    return this.http
      .get<MesureMeteo>(`/api/meteo/villes/${villeId}/actuelle`)
      .pipe(catchError((e: ApiErreur) => (e?.statut === 404 ? of(null) : throwError(() => e))));
  }

  // derniers releves de la ville, du plus recent au plus ancien
  historique(villeId: number, nombre = 8): Observable<MesureMeteo[]> {
    return this.http
      .get<MesureMeteo[]>(`/api/mesures/ville/${villeId}`)
      .pipe(map((liste) => [...liste].sort((a, b) => (b.dateMesure ?? '').localeCompare(a.dateMesure ?? '')).slice(0, nombre)));
  }

  // nouveau releve pour chaque ville suivie par l'utilisateur connecte
  collecterSuivies(): Observable<Collecte[]> {
    return this.http.post<Collecte[]>('/api/meteo/collectes/suivies', null);
  }
}
