import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { catchError, forkJoin, map, of } from 'rxjs';

import { Session } from '../../../core/auth/session';
import { Notification, PreferenceNotification, RegleAlerte } from './ms4.models';
import { VilleMs1, texteLisible } from './ms4-textes';

const BASE = '/api';

@Injectable({ providedIn: 'root' })
export class Ms4Api {
  private readonly http = inject(HttpClient);

  private readonly session = inject(Session);

  // identifiant keycloak (sub) de l'utilisateur connecte, le meme que pour les autres services
  get userId(): string {
    return this.session.identifiant() ?? '';
  }

  // Provisoire : token collé dans localStorage (clé "ms4_token")
  private get headers(): HttpHeaders {
    let token = '';
    try {
      token = localStorage.getItem('ms4_token') ?? '';
    } catch {
      /* stockage indisponible */
    }
    return token ? new HttpHeaders({ Authorization: `Bearer ${token}` }) : new HttpHeaders();
  }

  // ---- Règles ----
  listerRegles() {
    return this.http.get<RegleAlerte[]>(`${BASE}/regles`, {
      headers: this.headers,
      params: { userId: this.userId },
    });
  }

  creerRegle(r: Omit<RegleAlerte, 'id' | 'userId'>) {
    return this.http.post<RegleAlerte>(`${BASE}/regles`, { ...r, userId: this.userId }, { headers: this.headers });
  }

  modifierRegle(r: RegleAlerte) {
    return this.http.put<RegleAlerte>(`${BASE}/regles/${r.id}`, r, {
      headers: this.headers,
      params: { userId: this.userId },
    });
  }

  supprimerRegle(id: string) {
    return this.http.delete<void>(`${BASE}/regles/${id}`, {
      headers: this.headers,
      params: { userId: this.userId },
    });
  }

  // ---- Notifications ----
  listerNotifications() {
    const notifications = this.http.get<Notification[]>(`${BASE}/notifications`, {
      headers: this.headers,
      params: { userId: this.userId },
    });
    return forkJoin([notifications, this.villes()]).pipe(
      map(([liste, villes]) => liste.map((n) => ({ ...n, alerteMessage: texteLisible(n.alerteMessage, villes) }))),
    );
  }

  // ---- Villes (MS1), pour afficher leur nom ----
  villes() {
    return this.http
      .get<VilleMs1[]>(`${BASE}/villes`, { params: { nom: '' } })
      .pipe(catchError(() => of([] as VilleMs1[])));
  }

  marquerLue(id: string) {
    return this.http.patch<Notification>(`${BASE}/notifications/${id}/lue`, null, { headers: this.headers });
  }

  supprimerNotification(id: string) {
    return this.http.delete<void>(`${BASE}/notifications/${id}`, { headers: this.headers });
  }

  // ---- Préférences ----
  lirePreference() {
    return this.http.get<PreferenceNotification>(`${BASE}/preferences/${this.userId}`, { headers: this.headers });
  }

  creerPreference(p: { email: string; emailActif: boolean }) {
    return this.http.post<PreferenceNotification>(
      `${BASE}/preferences`,
      { ...p, userId: this.userId },
      { headers: this.headers },
    );
  }

  modifierPreference(p: PreferenceNotification) {
    return this.http.put<PreferenceNotification>(`${BASE}/preferences/${this.userId}`, p, {
      headers: this.headers,
    });
  }
}