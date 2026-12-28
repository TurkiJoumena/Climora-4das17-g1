import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import {
  Source,
  SourceRequest,
  SourceUpdateRequest,
  Station,
  StationRequest,
  TypeDonnees,
  Verification,
} from './ms2.models';

// appels vers /api/sources, le proxy les envoie a la gateway
@Injectable({ providedIn: 'root' })
export class SourceService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/sources';

  // chaque source arrive avec ses stations
  lister() {
    return this.http.get<Source[]>(this.url);
  }

  trouver(id: number) {
    return this.http.get<Source>(`${this.url}/${id}`);
  }

  active(type: TypeDonnees) {
    return this.http.get<Source>(`${this.url}/active`, { params: { type } });
  }

  creer(source: SourceRequest) {
    return this.http.post<Source>(this.url, source);
  }

  modifier(id: number, source: SourceUpdateRequest) {
    return this.http.put<Source>(`${this.url}/${id}`, source);
  }

  activer(id: number) {
    return this.http.patch<Source>(`${this.url}/${id}/activation`, null);
  }

  ajouterStation(sourceId: number, station: StationRequest) {
    return this.http.post<Station>(`${this.url}/${sourceId}/stations`, station);
  }

  // ms2 appelle tout de suite l'url de test de la source
  verifier(id: number) {
    return this.http.post<Verification>(`${this.url}/${id}/verifications`, null);
  }
}
