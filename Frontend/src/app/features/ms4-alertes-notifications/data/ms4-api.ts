import { HttpClient, HttpHeaders } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Session } from '../../../core/auth/session';
import { Notification, PreferenceNotification, RegleAlerte } from './ms4.models';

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
    return this.http.get<Notification[]>(`${BASE}/notifications`, {
      headers: this.headers,
      params: { userId: this.userId },
    });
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