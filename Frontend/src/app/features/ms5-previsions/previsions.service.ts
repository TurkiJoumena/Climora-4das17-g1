import { HttpClient, HttpParams } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

export type Condition = 'ENSOLEILLE' | 'NUAGEUX' | 'PLUIE' | 'ORAGE';

export interface PrevisionJour {
  date: string;
  tempMin: number | null;
  tempMax: number | null;
  probabilitePluie: number | null;
  condition: Condition;
}

export interface Prevision {
  id: number;
  villeId: number;
  dateGeneration: string;
  jours: PrevisionJour[];
}

export interface Ville {
  id: number;
  name: string;
  country: string;
}

@Injectable({ providedIn: 'root' })
export class PrevisionsService {
  private readonly http = inject(HttpClient);

  parVille(villeId: number) {
    return this.http.get<Prevision>(`/api/previsions/villes/${villeId}`);
  }

  // sans villeId : actualise toutes les villes connues (ADMIN)
  actualiser(villeId?: number) {
    const params = villeId ? new HttpParams().set('villeId', villeId) : undefined;
    return this.http.post<void>('/api/previsions/actualisations', null, { params });
  }

  supprimer(id: number) {
    return this.http.delete<void>(`/api/previsions/${id}`);
  }

  // villes de MS1 (nom vide = toutes les villes)
  villes(nom = '') {
    return this.http.get<Ville[]>('/api/villes', { params: { nom } });
  }
}
