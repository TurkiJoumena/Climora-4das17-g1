import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable, map } from 'rxjs';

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
    // ms1 demande le parametre nom (vide = toutes les villes) et renvoie le nom dans "name"
    return this.http
      .get<{ id: number; name: string }[]>('/api/villes', { params: { nom: '' } })
      .pipe(map((villes) => villes.map((v) => ({ id: v.id, nom: v.name }))));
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
