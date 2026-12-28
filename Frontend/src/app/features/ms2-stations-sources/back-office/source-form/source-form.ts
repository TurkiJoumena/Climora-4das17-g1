import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { MODES } from '../../ms2.libelles';
import { ModeAcces, Source, StatutSource, TypeDonnees } from '../../ms2.models';
import { SourceService } from '../../source.service';

// une seule page pour l'ajout (/nouvelle) et la modification (/:id/modifier)
@Component({
  selector: 'app-source-form',
  imports: [ReactiveFormsModule, RouterLink, EnTetePage, AlerteErreur, Icone],
  templateUrl: './source-form.html',
  styleUrl: './source-form.scss',
})
export class SourceForm implements OnInit {
  private readonly service = inject(SourceService);
  private readonly toasts = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  // id de la source dans l'adresse, absent pour un ajout
  private readonly id = this.route.snapshot.paramMap.get('id');
  protected readonly modification = this.id !== null;

  protected readonly titre = this.modification ? 'Modifier la source' : 'Ajouter une source';

  protected readonly source = signal<Source | null>(null);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly titreErreur = signal('');
  protected readonly envoiEnCours = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    nom: ['', Validators.required],
    urlApi: ['', Validators.required],
    urlTest: ['', Validators.required],
    typeDonnees: ['OBSERVATION' as TypeDonnees],
    modeAcces: ['STATION' as ModeAcces],
    priorite: [1, [Validators.required, Validators.min(1)]],
    statut: ['DISPONIBLE' as StatutSource],
  });

  ngOnInit(): void {
    if (this.id !== null) {
      this.service.trouver(Number(this.id)).subscribe({
        next: (source) => {
          this.source.set(source);
          this.form.patchValue(source);
        },
        error: (e: ApiErreur) => this.afficherErreur("La source n'a pas pu être chargée", e),
      });
    }
  }

  // texte sous le titre : en modification, rappelle le type et le mode qui ne changent pas
  protected description(): string {
    const source = this.source();
    if (!source) {
      return "La source est créée avec le statut Disponible. Vous pourrez ensuite l'activer depuis la liste.";
    }
    const type =
      source.typeDonnees === 'OBSERVATION' ? "Source d'observation" : 'Source de prévision';
    return `${type}, ${MODES[source.modeAcces].toLowerCase()}. Le type et le mode d'accès ne changent pas après la création.`;
  }

  enregistrer(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoiEnCours.set(true);
    this.erreur.set(null);
    const v = this.form.getRawValue();
    const appel = this.modification
      ? this.service.modifier(Number(this.id), {
          nom: v.nom,
          urlApi: v.urlApi,
          urlTest: v.urlTest,
          priorite: v.priorite,
          // le statut n'est envoye que s'il a change (une source active garde le sien)
          statut: v.statut !== this.source()?.statut ? v.statut : undefined,
        })
      : this.service.creer({
          nom: v.nom,
          urlApi: v.urlApi,
          urlTest: v.urlTest,
          typeDonnees: v.typeDonnees,
          modeAcces: v.modeAcces,
          priorite: v.priorite,
        });

    appel.subscribe({
      next: (source) => {
        this.toasts.succes(
          this.modification
            ? `${source.nom} a été modifiée.`
            : `${source.nom} a été ajoutée, avec le statut Disponible.`,
        );
        this.router.navigate(['/admin/sources']);
      },
      error: (e: ApiErreur) => {
        this.afficherErreur(
          this.modification ? "La source n'a pas été modifiée" : "La source n'a pas été ajoutée",
          e,
        );
        this.envoiEnCours.set(false);
      },
    });
  }

  private afficherErreur(titre: string, e: ApiErreur): void {
    this.titreErreur.set(titre);
    this.erreur.set(e);
  }
}
