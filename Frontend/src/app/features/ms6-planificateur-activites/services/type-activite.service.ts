import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

import { TypeActivite, TypeActivitePayload } from '../models/type-activite';

@Injectable({ providedIn: 'root' })
export class TypeActiviteService {
  private readonly http = inject(HttpClient);
  private readonly url = '/api/types-activites';

  lister(): Observable<TypeActivite[]> {
    return this.http.get<TypeActivite[]>(this.url);
  }
  creer(payload: TypeActivitePayload): Observable<TypeActivite> {
    return this.http.post<TypeActivite>(this.url, payload);
  }
  modifier(id: number, payload: TypeActivitePayload): Observable<TypeActivite> {
    return this.http.put<TypeActivite>(`${this.url}/${id}`, payload);
  }
  supprimer(id: number): Observable<void> {
    return this.http.delete<void>(`${this.url}/${id}`);
  }
}
