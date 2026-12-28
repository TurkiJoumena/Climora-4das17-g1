import { Component, OnInit, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { ApiErreur } from '@core/api/api-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Ms4Api } from '../../data/ms4-api';
import { RegleAlerte, TypeMesure } from '../../data/ms4.models';
import { VilleMs1, libelleMesure, uniteMesure } from '../../data/ms4-textes';

@Component({
  selector: 'app-regles',
  imports: [EnTetePage, FormsModule],
  templateUrl: './regles.html',
  styleUrl: './regles.css',
})
export class Regles implements OnInit {
  private readonly api = inject(Ms4Api);

  readonly regles = signal<RegleAlerte[]>([]);
  readonly villes = signal<VilleMs1[]>([]);
  readonly erreur = signal('');
  readonly chargement = signal(false);

  readonly types: TypeMesure[] = ['TEMPERATURE', 'VENT'];
  protected readonly libelleMesure = libelleMesure;
  protected readonly uniteMesure = uniteMesure;
  nouvelle = { villeId: 0, typeMesure: 'TEMPERATURE' as TypeMesure, seuil: 35 };

  ngOnInit(): void {
    // la liste des villes sert au choix par nom, l'id reste cache
    this.api.villes().subscribe((villes) => {
      this.villes.set(villes);
      if (!this.nouvelle.villeId && villes.length) {
        this.nouvelle.villeId = villes[0].id;
      }
    });
    this.charger();
  }

  nomVille(id: number): string {
    return this.villes().find((v) => v.id === id)?.name ?? (this.villes().length ? 'Ville inconnue' : '');
  }

  charger(): void {
    this.chargement.set(true);
    this.api.listerRegles().subscribe({
      next: (liste) => {
        this.regles.set(liste);
        this.erreur.set('');
        this.chargement.set(false);
      },
      error: (e: ApiErreur) => {
        this.erreur.set(this.message(e));
        this.chargement.set(false);
      },
    });
  }

  ajouter(): void {
    this.api.creerRegle({ ...this.nouvelle, active: true }).subscribe({
      next: () => this.charger(),
      error: (e: ApiErreur) => this.erreur.set(this.message(e)),
    });
  }

  basculer(r: RegleAlerte): void {
    this.api.modifierRegle({ ...r, active: !r.active }).subscribe({
      next: () => this.charger(),
      error: (e: ApiErreur) => this.erreur.set(this.message(e)),
    });
  }

  supprimer(r: RegleAlerte): void {
    if (!r.id || !confirm('Supprimer cette règle ?')) return;
    this.api.supprimerRegle(r.id).subscribe({
      next: () => this.charger(),
      error: (e: ApiErreur) => this.erreur.set(this.message(e)),
    });
  }

  // les erreurs arrivent deja converties par l'intercepteur commun
  private message(e: ApiErreur): string {
    switch (e.statut) {
      case 401: return 'Connectez-vous pour gérer vos règles.';
      case 403: return "Votre compte n'a pas accès aux règles d'alerte.";
      case 404: return 'Ville introuvable.';
      case 409: return 'Une règle identique existe déjà.';
      default: return e.message;
    }
  }
}
