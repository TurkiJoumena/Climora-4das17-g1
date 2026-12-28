import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { ActivitePlanifiee } from '../../models/activite-planifiee';
import { Evaluation } from '../../models/evaluation';
import { TypeActivite } from '../../models/type-activite';
import { ActiviteService, VilleActivite } from '../../services/activite.service';
import { TypeActiviteService } from '../../services/type-activite.service';

@Component({
  selector: 'app-activites',
  imports: [EnTetePage, ReactiveFormsModule, DatePipe],
  templateUrl: './activites.html',
  styleUrl: './activites.scss',
})
export class Activites {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(ActiviteService);
  private readonly typesService = inject(TypeActiviteService);
  private readonly toasts = inject(ToastService);
  readonly activites = signal<ActivitePlanifiee[]>([]);
  readonly types = signal<TypeActivite[]>([]);
  readonly villes = signal<VilleActivite[]>([]);
  readonly evaluations = signal<Record<number, Evaluation[]>>({});
  readonly chargement = signal(true);
  readonly erreur = signal<ApiErreur | null>(null);
  readonly editionId = signal<number | null>(null);
  readonly form = this.fb.nonNullable.group({
    villeId: [0, Validators.min(1)],
    date: ['', Validators.required],
    typeId: [0, Validators.min(1)],
  });

  constructor() {
    this.charger();
    this.chargerTypes();
    this.chargerVilles();
  }
  messageErreur(e: ApiErreur): string {
    return e.statut === 401
      ? 'Votre session a expiré. Reconnectez-vous pour continuer.'
      : e.statut === 403
        ? 'Votre compte ne dispose pas des droits nécessaires.'
        : e.statut === 404
          ? 'Cette activité est introuvable ou n’est plus accessible.'
          : e.statut === 503
            ? 'Un service nécessaire est momentanément indisponible. Réessayez plus tard.'
            : e.message;
  }
  charger(): void {
    this.chargement.set(true);
    this.service.mesActivites().subscribe({
      next: (a) => {
        this.activites.set(a);
        this.chargement.set(false);
      },
      error: (e: ApiErreur) => {
        this.erreur.set(e);
        this.chargement.set(false);
      },
    });
  }
  chargerTypes(): void {
    this.typesService
      .lister()
      .subscribe({ next: (v) => this.types.set(v), error: (e: ApiErreur) => this.erreur.set(e) });
  }
  chargerVilles(): void {
    this.service
      .villes()
      .subscribe({ next: (v) => this.villes.set(v), error: (e: ApiErreur) => this.erreur.set(e) });
  }
  editer(a: ActivitePlanifiee): void {
    this.editionId.set(a.id);
    this.form.setValue({ villeId: a.villeId, date: a.date, typeId: a.typeActiviteId ?? 0 });
  }
  reinitialiser(): void {
    this.editionId.set(null);
    this.form.reset({ villeId: 0, date: '', typeId: 0 });
  }
  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.erreur.set(null);
    const v = this.form.getRawValue();
    const id = this.editionId();
    const payload = {
      villeId: Number(v.villeId),
      date: v.date,
      typeActiviteId: Number(v.typeId),
    };
    (id === null ? this.service.planifier(payload) : this.service.modifier(id, payload)).subscribe({
      next: () => {
        this.toasts.succes(id === null ? 'Activité planifiée.' : 'Activité modifiée.');
        this.reinitialiser();
        this.charger();
      },
      error: (e: ApiErreur) => this.erreur.set(e),
    });
  }
  annuler(a: ActivitePlanifiee): void {
    if (confirm('Annuler cette activité ?'))
      this.service.annuler(a.id).subscribe({
        next: () => {
          this.toasts.succes('Activité annulée.');
          this.charger();
        },
        error: (e: ApiErreur) => this.erreur.set(e),
      });
  }
  voirEvaluations(a: ActivitePlanifiee): void {
    this.service.evaluations(a.id).subscribe({
      next: (items) => this.evaluations.update((v) => ({ ...v, [a.id]: items })),
      error: (e: ApiErreur) => this.erreur.set(e),
    });
  }
  ville(id: number): string {
    return this.villes().find((v) => v.id === id)?.nom ?? `Ville ${id}`;
  }
  type(a: ActivitePlanifiee): string {
    return a.typeActiviteNom ?? 'Type inconnu';
  }
}
