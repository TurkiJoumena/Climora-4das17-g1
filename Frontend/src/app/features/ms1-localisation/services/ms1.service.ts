import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';
import { Observable } from 'rxjs';

// Représente une ville retournée par le Backend MS1
export interface Ville {
  id: number;
  name: string;
  country: string;
  latitude: number;
  longitude: number;
  timezone: string | null;
}

// Données nécessaires pour créer ou modifier une ville
export type VillePayload = Omit<Ville, 'id'>;

// Représente un favori retourné par le Backend
export interface Favori {
  id: number;
  userId: string;
  dateAjout: string;
  city: Ville;
}

@Injectable({
  providedIn: 'root',
})
export class Ms1Service {
  private readonly http = inject(HttpClient);

  private readonly villesUrl = '/api/villes';
  private readonly favorisUrl = '/api/favoris';

  // Rechercher les villes par leur nom.
  // Un nom vide permet de demander toutes les villes.
  rechercherVilles(nom: string): Observable<Ville[]> {
    return this.http.get<Ville[]>(this.villesUrl, {
      params: { nom },
    });
  }

  // Consulter une ville par son identifiant
  obtenirVille(id: number): Observable<Ville> {
    return this.http.get<Ville>(`${this.villesUrl}/${id}`);
  }

  // Récupérer les villes suivies par l'utilisateur connecté
  obtenirVillesSuivies(): Observable<Ville[]> {
    return this.http.get<Ville[]>(`${this.villesUrl}/suivies`);
  }

  // Récupérer les favoris de l'utilisateur connecté
  obtenirFavoris(): Observable<Favori[]> {
    return this.http.get<Favori[]>(this.favorisUrl);
  }

  // Ajouter une ville aux favoris
  ajouterFavori(cityId: number): Observable<Favori> {
    return this.http.post<Favori>(this.favorisUrl, { cityId });
  }

  // Supprimer un favori avec son propre identifiant
  supprimerFavori(favoriteId: number): Observable<void> {
    return this.http.delete<void>(`${this.favorisUrl}/${favoriteId}`);
  }

  // Ajouter une ville (ADMIN)
  ajouterVille(ville: VillePayload): Observable<Ville> {
    return this.http.post<Ville>(this.villesUrl, ville);
  }

  // Modifier une ville (ADMIN)
  modifierVille(id: number, ville: VillePayload): Observable<Ville> {
    return this.http.put<Ville>(`${this.villesUrl}/${id}`, ville);
  }

  // Supprimer une ville (ADMIN)
  supprimerVille(id: number): Observable<void> {
    return this.http.delete<void>(`${this.villesUrl}/${id}`);
  }
}
