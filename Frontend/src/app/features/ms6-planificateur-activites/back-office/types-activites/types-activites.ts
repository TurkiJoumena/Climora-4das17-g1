import { Component, inject, signal } from '@angular/core';
import { FormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { TypeActivite } from '../../models/type-activite';
import { TypeActiviteService } from '../../services/type-activite.service';

@Component({
  selector: 'app-types-activites',
  imports: [EnTetePage, ReactiveFormsModule],
  templateUrl: './types-activites.html',
})
export class TypesActivites {
  private readonly fb = inject(FormBuilder);
  private readonly service = inject(TypeActiviteService);
  private readonly toasts = inject(ToastService);
  readonly types = signal<TypeActivite[]>([]);
  readonly chargement = signal(true);
  readonly enregistrement = signal(false);
  readonly erreur = signal<ApiErreur | null>(null);
  readonly editionId = signal<number | null>(null);
  readonly form = this.fb.nonNullable.group({
    nom: ['', Validators.required],
    tempMin: [0, Validators.required],
    tempMax: [0, Validators.required],
    probabilitePluieMax: [0, [Validators.required, Validators.min(0), Validators.max(100)]],
  });
  constructor() {
    this.charger();
  }
  messageErreur(e: ApiErreur): string {
    return e.statut === 401
      ? 'Votre session a expiré. Reconnectez-vous pour continuer.'
      : e.statut === 403
        ? 'Votre compte ne dispose pas des droits nécessaires.'
        : e.statut === 409
          ? 'Conflit : vérifiez que le nom est unique et que le type peut être supprimé.'
          : e.message;
  }
  charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.service.lister().subscribe({
      next: (v) => {
        this.types.set(v);
        this.chargement.set(false);
      },
      error: (e: ApiErreur) => {
        this.erreur.set(e);
        this.chargement.set(false);
      },
    });
  }
  commencerEdition(t: TypeActivite): void {
    this.editionId.set(t.id);
    this.form.setValue({
      nom: t.nom,
      tempMin: t.tempMin ?? 0,
      tempMax: t.tempMax ?? 0,
      probabilitePluieMax: t.probabilitePluieMax ?? 0,
    });
  }
  reinitialiser(): void {
    this.editionId.set(null);
    this.form.reset({ nom: '', tempMin: 0, tempMax: 0, probabilitePluieMax: 0 });
  }
  enregistrer(): void {
    if (this.form.invalid || this.form.value.tempMin! > this.form.value.tempMax!) {
      this.form.markAllAsTouched();
      return;
    }
    this.enregistrement.set(true);
    this.erreur.set(null);
    const id = this.editionId();
    const p = this.form.getRawValue();
    (id === null ? this.service.creer(p) : this.service.modifier(id, p)).subscribe({
      next: () => {
        this.toasts.succes(id === null ? 'Type d’activité ajouté.' : 'Type d’activité modifié.');
        this.reinitialiser();
        this.enregistrement.set(false);
        this.charger();
      },
      error: (e: ApiErreur) => {
        this.erreur.set(e);
        this.enregistrement.set(false);
      },
    });
  }
  supprimer(t: TypeActivite): void {
    if (confirm(`Supprimer le type « ${t.nom} » ?`))
      this.service.supprimer(t.id).subscribe({
        next: () => {
          this.toasts.succes('Type d’activité supprimé.');
          this.charger();
        },
        error: (e: ApiErreur) => this.erreur.set(e),
      });
  }
}
