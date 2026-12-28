import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ApiErreur } from '@core/api/api-erreur';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { Source, StationsVille, Ville } from '../../ms2.models';
import { SourceService } from '../../source.service';
import { StationService } from '../../station.service';
import { VilleService } from '../../ville.service';

@Component({
  selector: 'app-stations-proches',
  imports: [ReactiveFormsModule, DecimalPipe, EnTetePage, AlerteErreur, Icone],
  templateUrl: './stations-proches.html',
  styleUrl: './stations-proches.scss',
})
export class StationsProches implements OnInit {
  private readonly service = inject(StationService);
  private readonly villeService = inject(VilleService);
  private readonly sourceService = inject(SourceService);

  // villes de ms1, null tant qu'elles ne sont pas arrivees
  protected readonly villes = signal<Ville[] | null>(null);
  protected readonly erreurVilles = signal<ApiErreur | null>(null);

  // null tant qu'aucune recherche n'a abouti
  protected readonly resultat = signal<StationsVille | null>(null);
  protected readonly erreur = signal<ApiErreur | null>(null);

  // source d'observation active : si elle mesure par coordonnees, il n'y a pas de station a montrer
  protected readonly sourceActive = signal<Source | null>(null);
  protected readonly parCoordonnees = computed(
    () => this.sourceActive()?.modeAcces === 'COORDONNEES',
  );

  protected readonly form = inject(NonNullableFormBuilder).group({
    villeId: [0, [Validators.required, Validators.min(1)]],
    rayon: [100, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    this.sourceService.active('OBSERVATION').subscribe({
      next: (source) => this.sourceActive.set(source),
      error: () => this.sourceActive.set(null),
    });

    this.villeService.lister().subscribe({
      next: (liste) => {
        this.villes.set(liste);
        this.erreurVilles.set(null);
        // sousse par defaut si ms1 la connait, sinon la premiere ville
        const depart = liste.find((v) => v.name.toLowerCase() === 'sousse') ?? liste[0];
        if (depart) {
          this.form.controls.villeId.setValue(depart.id);
          this.chercher();
        }
      },
      error: (e: ApiErreur) => this.erreurVilles.set(e),
    });
  }

  chercher(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.service.prochesDeVille(v.villeId, v.rayon).subscribe({
      next: (r) => {
        this.resultat.set(r);
        this.erreur.set(null);
      },
      error: (e: ApiErreur) => {
        this.resultat.set(null);
        this.erreur.set(e);
      },
    });
  }
}
