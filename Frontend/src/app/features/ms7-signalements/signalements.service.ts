import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { ApiErreur, versApiErreur } from '../../core/api/api-erreur';

export type TypePhenomene = 'PLUIE_FORTE' | 'GRELE' | 'VENT_VIOLENT' | 'AUTRE';
export type StatutSignalement = 'EN_ATTENTE' | 'CONFIRME' | 'REJETE';
export type ValeurVote = 'CONFIRME' | 'INFIRME';
export type ActionModeration = 'VALIDER' | 'SUPPRIMER';

export interface Signalement {
  id: number;
  userId: string;
  villeId: number;
  type: TypePhenomene;
  statut: StatutSignalement;
  dateCreation: string;
}

export interface Ville {
  id: number;
  name: string;
  country: string;
}

export const LIBELLE_TYPE: Record<TypePhenomene, string> = {
  PLUIE_FORTE: 'Pluie forte',
  GRELE: 'Grêle',
  VENT_VIOLENT: 'Vent violent',
  AUTRE: 'Autre',
};

export const LIBELLE_STATUT: Record<StatutSignalement, string> = {
  EN_ATTENTE: 'En attente',
  CONFIRME: 'Confirmé',
  REJETE: 'Rejeté',
};

export function enErreur(e: unknown): ApiErreur {
  const x = e as Partial<ApiErreur> | null;
  return x && typeof x.statut === 'number' && typeof x.message === 'string' ? (x as ApiErreur) : versApiErreur(e);
}

// ms7 enregistre ses dates en utc (DateTime.UtcNow) mais les renvoie sans fuseau : on l'ajoute avant de convertir
export function heureLocale(iso: string): string {
  const utc = /(z|[+-]\d{2}:?\d{2})$/i.test(iso) ? iso : `${iso}Z`;
  return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(utc));
}

@Injectable({ providedIn: 'root' })
export class SignalementsService {
  private readonly http = inject(HttpClient);

  liste() {
    return this.http.get<Signalement[]>('/api/signalements');
  }

  creer(villeId: number, type: TypePhenomene) {
    return this.http.post<Signalement>('/api/signalements', { villeId, type });
  }

  voter(id: number, valeur: ValeurVote) {
    return this.http.post<unknown>(`/api/signalements/${id}/votes`, { valeur });
  }

  villes() {
    return this.http.get<Ville[]>('/api/villes', { params: { nom: '' } });
  }

  moderer(id: number, action: ActionModeration) {
    return this.http.post<unknown>(`/api/signalements/${id}/moderations`, { action });
  }
}
