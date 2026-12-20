import { DecimalPipe } from '@angular/common';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { ActivatedRoute, RouterLink } from '@angular/router';

import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone } from '@shared/ui/icone/icone';
import { MODES, STATUTS_SOURCE, STATUTS_STATION, TYPES } from '../../ms2.libelles';
import { Source, Station, StatutStation, TypeDonnees } from '../../ms2.models';
import { SourceService } from '../../source.service';
import { StationService } from '../../station.service';

@Component({
  selector: 'app-sources',
  imports: [RouterLink, DecimalPipe, EnTetePage, AlerteErreur, Icone],
  templateUrl: './sources.html',
  styleUrl: './sources.scss',
})
export class Sources implements OnInit {
  private readonly sourceService = inject(SourceService);
  private readonly stationService = inject(StationService);
  private readonly toasts = inject(ToastService);
  private readonly route = inject(ActivatedRoute);

  protected readonly statutsSource = STATUTS_SOURCE;
  protected readonly statutsStation = STATUTS_STATION;
  protected readonly listeStatutsStation: StatutStation[] = [
    'EN_SERVICE',
    'MAINTENANCE',
    'HORS_SERVICE',
  ];
  protected readonly types = TYPES;
  protected readonly modes = MODES;

  protected readonly sources = signal<Source[]>([]);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly filtre = signal<TypeDonnees | null>(null);
  protected readonly sourceChoisieId = signal<number | null>(null);

  // les deux cartes du haut : la source active de chaque type
  protected readonly cartes = computed(() => [
    {
      type: 'OBSERVATION',
      titre: 'Observation (météo actuelle)',
      icone: 'antenne',
      source: this.sourceActive('OBSERVATION'),
    },
    {
      type: 'PREVISION',
      titre: 'Prévision',
      icone: 'calendrier',
      source: this.sourceActive('PREVISION'),
    },
  ]);

  protected readonly sourcesFiltrees = computed(() => {
    const type = this.filtre();
    return type ? this.sources().filter((s) => s.typeDonnees === type) : this.sources();
  });

  protected readonly sourceChoisie = computed(() =>
    this.sources().find((s) => s.id === this.sourceChoisieId()),
  );

  // phrase du message apres un changement de statut
  private readonly phrases: Record<StatutStation, string> = {
    EN_SERVICE: 'est de nouveau en service.',
    MAINTENANCE: 'est en maintenance. Elle ne sert plus aux relevés.',
    HORS_SERVICE: 'est hors service. Elle ne sert plus aux relevés.',
  };

  ngOnInit(): void {
    // au retour du formulaire d'une station, on garde la meme source
    const source = this.route.snapshot.queryParamMap.get('source');
    if (source) {
      this.sourceChoisieId.set(Number(source));
    }
    this.charger();
  }

  charger(): void {
    this.sourceService.lister().subscribe({
      next: (liste) => {
        this.sources.set(liste);
        this.erreur.set(null);
        if (!this.sourceChoisie()) {
          this.sourceChoisieId.set(this.sourceParDefaut(liste));
        }
      },
      error: (e: ApiErreur) => this.erreur.set(e),
    });
  }

  activer(source: Source): void {
    this.sourceService.activer(source.id).subscribe({
      next: () => {
        this.toasts.succes(
          `${source.nom} est maintenant la source active (${this.types[source.typeDonnees].toLowerCase()}).`,
        );
        this.charger();
      },
      error: (e: ApiErreur) => this.toasts.erreur(e.message),
    });
  }

  // ms2 appelle l'url de test tout de suite ; apres 3 echecs de suite la source passe en degradee
  verifier(source: Source): void {
    this.sourceService.verifier(source.id).subscribe({
      next: (v) => {
        if (v.disponible) {
          this.toasts.succes(`${source.nom} répond (${v.tempsReponseMs} ms).`);
        } else {
          this.toasts.erreur(
            `${source.nom} ne répond pas. Après 3 échecs de suite, elle passe en dégradée et la source de secours prend le relais.`,
          );
        }
        this.charger();
      },
      error: (e: ApiErreur) => this.toasts.erreur(e.message),
    });
  }

  choisirSource(id: string): void {
    this.sourceChoisieId.set(Number(id));
  }

  // le message propose d'annuler, sauf quand on est deja en train d'annuler
  changerStatut(station: Station, valeur: string, annulable = true): void {
    const statut = valeur as StatutStation;
    const ancien = station.statut;
    this.stationService.changerStatut(station.id, statut).subscribe({
      next: () => {
        const texte = `${station.nom} (${station.codeExterne}) ${this.phrases[statut]}`;
        const annuler = {
          libelle: 'Annuler',
          executer: () => this.changerStatut(station, ancien, false),
        };
        this.toasts.succes(texte, annulable ? annuler : undefined);
        this.charger();
      },
      error: (e: ApiErreur) => {
        this.toasts.erreur(e.message);
        this.charger();
      },
    });
  }

  supprimer(station: Station): void {
    if (!confirm(`Supprimer la station ${station.nom} (${station.codeExterne}) ?`)) {
      return;
    }
    this.stationService.supprimer(station.id).subscribe({
      next: () => {
        this.toasts.succes(`${station.nom} a été supprimée.`);
        this.charger();
      },
      error: (e: ApiErreur) => this.toasts.erreur(e.message),
    });
  }

  protected detail(source: Source): string {
    if (source.modeAcces === 'COORDONNEES') {
      return 'Par coordonnées de la ville';
    }
    const n = source.stations.filter((s) => s.statut === 'EN_SERVICE').length;
    return `Par station, ${n} station${n > 1 ? 's' : ''} en service`;
  }

  protected sansProtocole(url: string): string {
    return url.replace(/^https?:\/\//, '');
  }

  private sourceActive(type: TypeDonnees): Source | undefined {
    return this.sources().find((s) => s.typeDonnees === type && s.statut === 'ACTIVE');
  }

  // par defaut, la source qui a des stations (interrogee par station)
  private sourceParDefaut(liste: Source[]): number | null {
    const parStation =
      liste.find((s) => s.modeAcces === 'STATION' && s.statut === 'ACTIVE') ??
      liste.find((s) => s.modeAcces === 'STATION');
    return (parStation ?? liste[0])?.id ?? null;
  }
}
