import { Component, OnInit, inject, signal } from '@angular/core';
import { NonNullableFormBuilder, ReactiveFormsModule, Validators } from '@angular/forms';
import { ActivatedRoute, Router, RouterLink } from '@angular/router';

import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { StationRequest } from '../../ms2.models';
import { SourceService } from '../../source.service';
import { StationService } from '../../station.service';

// ajout : /:id/stations/nouvelle (id de la source), modification : /stations/:stationId/modifier
@Component({
  selector: 'app-station-form',
  imports: [ReactiveFormsModule, RouterLink, EnTetePage, AlerteErreur, Icone],
  templateUrl: './station-form.html',
  styleUrl: './station-form.scss',
})
export class StationForm implements OnInit {
  private readonly sourceService = inject(SourceService);
  private readonly stationService = inject(StationService);
  private readonly toasts = inject(ToastService);
  private readonly route = inject(ActivatedRoute);
  private readonly router = inject(Router);

  private readonly stationId = this.route.snapshot.paramMap.get('stationId');
  protected readonly modification = this.stationId !== null;
  protected readonly titre = this.modification ? 'Modifier la station' : 'Ajouter une station';

  protected readonly sourceId = signal<number | null>(null);
  protected readonly nomSource = signal('');
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly titreErreur = signal('');
  protected readonly envoiEnCours = signal(false);

  protected readonly form = inject(NonNullableFormBuilder).group({
    nom: ['', Validators.required],
    codeExterne: ['', [Validators.required, Validators.pattern(/^[A-Za-z]{4}$/)]],
    latitude: [
      null as number | null,
      [Validators.required, Validators.min(-90), Validators.max(90)],
    ],
    longitude: [
      null as number | null,
      [Validators.required, Validators.min(-180), Validators.max(180)],
    ],
  });

  ngOnInit(): void {
    if (this.stationId !== null) {
      this.stationService.trouver(Number(this.stationId)).subscribe({
        next: (station) => {
          this.form.patchValue(station);
          this.chargerSource(station.sourceId);
        },
        error: (e: ApiErreur) => this.afficherErreur("La station n'a pas pu être chargée", e),
      });
    } else {
      this.chargerSource(Number(this.route.snapshot.paramMap.get('id')));
    }
  }

  protected description(): string {
    const nom = this.nomSource();
    const debut = nom ? `Station de la source ${nom}.` : '';
    return this.modification ? debut : `${debut} Elle est créée en service.`.trim();
  }

  enregistrer(): void {
    const sourceId = this.sourceId();
    if (this.form.invalid || sourceId === null) {
      this.form.markAllAsTouched();
      return;
    }
    this.envoiEnCours.set(true);
    this.erreur.set(null);
    const v = this.form.getRawValue();
    const station: StationRequest = {
      nom: v.nom,
      codeExterne: v.codeExterne.toUpperCase(),
      latitude: Number(v.latitude),
      longitude: Number(v.longitude),
    };
    const appel = this.modification
      ? this.stationService.modifier(Number(this.stationId), station)
      : this.sourceService.ajouterStation(sourceId, station);

    appel.subscribe({
      next: (s) => {
        this.toasts.succes(
          this.modification ? `${s.nom} a été modifiée.` : `${s.nom} a été ajoutée, en service.`,
        );
        // retour a la liste, sur la meme source
        this.router.navigate(['/admin/sources'], { queryParams: { source: s.sourceId } });
      },
      error: (e: ApiErreur) => {
        this.afficherErreur(
          this.modification ? "La station n'a pas été modifiée" : "La station n'a pas été ajoutée",
          e,
        );
        this.envoiEnCours.set(false);
      },
    });
  }

  private chargerSource(id: number): void {
    this.sourceId.set(id);
    this.sourceService.trouver(id).subscribe({
      next: (source) => this.nomSource.set(source.nom),
      error: (e: ApiErreur) =>
        this.afficherErreur("La source de cette station n'a pas pu être chargée", e),
    });
  }

  private afficherErreur(titre: string, e: ApiErreur): void {
    this.titreErreur.set(titre);
    this.erreur.set(e);
  }
}
