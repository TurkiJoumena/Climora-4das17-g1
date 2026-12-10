import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Station, StationProche, StationRequest, StatutStation } from './ms2.models';

// appels vers /api/stations
@Injectable({ providedIn: 'root' })
export class StationService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/stations';

  proches(lat: number, lon: number, rayon: number) {
    return this.http.get<StationProche[]>(`${this.url}/proches`, { params: { lat, lon, rayon } });
  }

  trouver(id: number) {
    return this.http.get<Station>(`${this.url}/${id}`);
  }

  modifier(id: number, station: StationRequest) {
    return this.http.put<Station>(`${this.url}/${id}`, station);
  }

  changerStatut(id: number, statut: StatutStation) {
    return this.http.patch<Station>(`${this.url}/${id}/statut`, { statut });
  }

  supprimer(id: number) {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
