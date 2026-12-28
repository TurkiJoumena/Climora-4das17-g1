import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { ActivitePlanifiee, PlanifierActivitePayload } from '../models/activite-planifiee';
import { Evaluation } from '../models/evaluation';

export interface VilleActivite {
  id: number;
  nom: string;
}

@Injectable({ providedIn: 'root' })
export class ActiviteService {
  private readonly http = inject(HttpClient);

  mesActivites(): Observable<ActivitePlanifiee[]> {
    return this.http.get<ActivitePlanifiee[]>('/api/activites/me');
  }
  villes(): Observable<VilleActivite[]> {
    return this.http.get<VilleActivite[]>('/api/villes');
  }
  planifier(payload: PlanifierActivitePayload): Observable<ActivitePlanifiee> {
    return this.http.post<ActivitePlanifiee>('/api/activites', payload);
  }
  modifier(id: number, payload: PlanifierActivitePayload): Observable<ActivitePlanifiee> {
    return this.http.put<ActivitePlanifiee>(`/api/activites/${id}`, payload);
  }
  annuler(id: number): Observable<ActivitePlanifiee> {
    return this.http.put<ActivitePlanifiee>(`/api/activites/${id}/cancel`, {});
  }
  evaluations(id: number): Observable<Evaluation[]> {
    return this.http.get<Evaluation[]>(`/api/evaluations/${id}`);
  }
}
