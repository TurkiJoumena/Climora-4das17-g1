import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Ms4Api } from '../../data/ms4-api';
import { RegleAlerte, TypeMesure } from '../../data/ms4.models';

@Component({
  selector: 'app-regles',
  imports: [EnTetePage, FormsModule],
  templateUrl: './regles.html',
  styleUrl: './regles.css',
})
export class Regles implements OnInit {
  private readonly api = inject(Ms4Api);

  readonly regles = signal<RegleAlerte[]>([]);
  readonly erreur = signal('');
  readonly chargement = signal(false);

  readonly types: TypeMesure[] = ['TEMPERATURE', 'VENT'];
  nouvelle = { villeId: 1, typeMesure: 'TEMPERATURE' as TypeMesure, seuil: 35 };

  ngOnInit(): void {
    this.charger();
  }

  charger(): void {
    this.chargement.set(true);
    this.api.listerRegles().subscribe({
      next: (liste) => {
        this.regles.set(liste);
        this.erreur.set('');
        this.chargement.set(false);
      },
      error: (e: HttpErrorResponse) => {
        this.erreur.set(this.message(e));
        this.chargement.set(false);
      },
    });
  }

  ajouter(): void {
    this.api.creerRegle({ ...this.nouvelle, active: true }).subscribe({
      next: () => this.charger(),
      error: (e: HttpErrorResponse) => this.erreur.set(this.message(e)),
    });
  }

  basculer(r: RegleAlerte): void {
    this.api.modifierRegle({ ...r, active: !r.active }).subscribe({
      next: () => this.charger(),
      error: (e: HttpErrorResponse) => this.erreur.set(this.message(e)),
    });
  }

  supprimer(r: RegleAlerte): void {
    if (!r.id || !confirm('Supprimer cette règle ?')) return;
    this.api.supprimerRegle(r.id).subscribe({
      next: () => this.charger(),
      error: (e: HttpErrorResponse) => this.erreur.set(this.message(e)),
    });
  }

  private message(e: HttpErrorResponse): string {
    switch (e.status) {
      case 0: return 'Service alertes injoignable.';
      case 401: return 'Non connecté : token manquant ou expiré.';
      case 403: return 'Accès refusé : rôle USER requis.';
      case 404: return 'Ville introuvable (service localisation).';
      case 409: return 'Une règle identique existe déjà.';
      case 503: return 'Service localisation indisponible.';
      default: return e.error?.message ?? 'Erreur inattendue.';
    }
  }
}