import { Component, inject, signal } from '@angular/core';
import { DatePipe } from '@angular/common';
import { AbstractControl, FormBuilder, ReactiveFormsModule, ValidationErrors, Validators } from '@angular/forms';
import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { ActivitePlanifiee } from '../../models/activite-planifiee';
import { Evaluation } from '../../models/evaluation';
import { TypeActivite } from '../../models/type-activite';
import { ActiviteService, VilleActivite } from '../../services/activite.service';
import { TypeActiviteService } from '../../services/type-activite.service';

// date locale au format du champ date (aaaa-mm-jj), decalee de quelques jours
function jourIso(decalage: number): string {
  const d = new Date();
  d.setDate(d.getDate() + decalage);
  const deux = (n: number) => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${deux(d.getMonth() + 1)}-${deux(d.getDate())}`;
}

const STATUTS: Record<string, string> = { PLANIFIEE: 'Planifiée', COMPROMISE: 'Compromise', ANNULEE: 'Annulée' };
const VERDICTS: Record<string, string> = { FAVORABLE: 'Favorable', RISQUE: 'Risquée', DECONSEILLE: 'Déconseillée' };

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
  // ms5 ne prevoit la meteo que pour aujourd'hui et les 6 jours suivants
  protected readonly dateMin = jourIso(0);
  protected readonly dateMax = jourIso(6);
  readonly form = this.fb.nonNullable.group({
    villeId: [0, Validators.min(1)],
    date: ['', [Validators.required, (c: AbstractControl) => this.datePrevue(c.value)]],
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
      // ms6 repond 500 quand ms5 n'a pas de prevision pour ce jour
      error: (e: ApiErreur) =>
        this.erreur.set(
          e.statut === 500
            ? {
                statut: 500,
                message:
                  "Impossible d'évaluer cette activité : aucune prévision météo n'est disponible pour cette ville à cette date. Choisissez un autre jour.",
              }
            : e,
        ),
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
    return this.villes().find((v) => v.id === id)?.nom ?? (this.villes().length ? 'Ville inconnue' : '');
  }
  statut(a: ActivitePlanifiee): string {
    return STATUTS[a.statut] ?? a.statut;
  }
  verdict(ev: Evaluation): string {
    return VERDICTS[ev.verdict] ?? ev.verdict;
  }
  private datePrevue(date: string): ValidationErrors | null {
    if (!date) {
      return null;
    }
    return date < this.dateMin ? { datePassee: true } : date > this.dateMax ? { tropLoin: true } : null;
  }
  type(a: ActivitePlanifiee): string {
    return a.typeActiviteNom ?? 'Type inconnu';
  }
}
