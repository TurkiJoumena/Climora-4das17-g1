import { HttpClient } from '@angular/common/http';
import { Injectable, inject } from '@angular/core';

import { Ville } from './ms2.models';

// villes de ms1, pour choisir autour de quelle ville chercher les stations
@Injectable({ providedIn: 'root' })
export class VilleService {
  private readonly http = inject(HttpClient);

  // ms1 renvoie les villes dont le nom contient le texte, un texte vide les renvoie toutes
  lister() {
    return this.http.get<Ville[]>('/api/villes', { params: { nom: '' } });
  }
}
