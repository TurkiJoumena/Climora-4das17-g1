import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';

import { ApiErreur } from '@core/api/api-erreur';
import { AFaire } from '@shared/ui/a-faire/a-faire';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { StationProche } from '../../ms2.models';
import { StationService } from '../../station.service';

@Component({
  selector: 'app-stations-proches',
  imports: [ReactiveFormsModule, DecimalPipe, EnTetePage, AlerteErreur, AFaire, Icone],
  templateUrl: './stations-proches.html',
  styleUrl: './stations-proches.scss',
})
export class StationsProches implements OnInit {
  private readonly service = inject(StationService);

  // null tant qu'aucune recherche n'a abouti
  protected readonly stations = signal<StationProche[] | null>(null);
  protected readonly erreur = signal<ApiErreur | null>(null);

  // en attendant la liste des villes de ms1 : un point de depart (sousse)
  protected readonly form = inject(NonNullableFormBuilder).group({
    latitude: [35.83, [Validators.required, Validators.min(-90), Validators.max(90)]],
    longitude: [10.61, [Validators.required, Validators.min(-180), Validators.max(180)]],
    rayon: [100, [Validators.required, Validators.min(1)]],
  });

  ngOnInit(): void {
    this.chercher();
  }

  chercher(): void {
    if (this.form.invalid) {
      this.form.markAllAsTouched();
      return;
    }
    const v = this.form.getRawValue();
    this.service.proches(v.latitude, v.longitude, v.rayon).subscribe({
      next: (liste) => {
        this.stations.set(liste);
        this.erreur.set(null);
      },
      error: (e: ApiErreur) => {
        this.stations.set(null);
        this.erreur.set(e);
      },
    });
  }
}
