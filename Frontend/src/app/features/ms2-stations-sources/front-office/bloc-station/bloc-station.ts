import { DecimalPipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';
import { forkJoin } from 'rxjs';

import { ApiErreur } from '@core/api/api-erreur';
import { Icone } from '@shared/ui/icone/icone';
import { Source, StationProche } from '../../ms2.models';
import { SourceService } from '../../source.service';
import { StationService } from '../../station.service';

// bloc affiche sur la page d'accueil : la station la plus proche et la source de la meteo actuelle
@Component({
  selector: 'app-bloc-station',
  imports: [RouterLink, DecimalPipe, Icone],
  templateUrl: './bloc-station.html',
  styleUrl: './bloc-station.scss',
})
export class BlocStation implements OnInit {
  private readonly stationService = inject(StationService);
  private readonly sourceService = inject(SourceService);

  // l'accueil n'a pas encore de ville choisie, sousse en attendant
  protected readonly ville = { nom: 'Sousse', latitude: 35.83, longitude: 10.61 };

  protected readonly station = signal<StationProche | null>(null);
  protected readonly source = signal<Source | null>(null);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly charge = signal(false);

  ngOnInit(): void {
    forkJoin({
      source: this.sourceService.active('OBSERVATION'),
      stations: this.stationService.proches(this.ville.latitude, this.ville.longitude, 100),
    }).subscribe({
      next: ({ source, stations }) => {
        this.source.set(source);
        // la liste arrive triee, de la plus proche a la plus lointaine
        this.station.set(stations[0] ?? null);
        this.charge.set(true);
      },
      error: (e: ApiErreur) => this.erreur.set(e),
    });
  }
}
