import { Component, inject, signal } from '@angular/core';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { ApiErreur } from '../../../../core/api/api-erreur';
import { ToastService } from '../../../../core/toasts/toast.service';
import {
  LIBELLE_STATUT,
  LIBELLE_TYPE,
  Signalement,
  SignalementsService,
  TypePhenomene,
  ValeurVote,
  Ville,
  enErreur,
  heureLocale,
} from '../../signalements.service';

@Component({
  selector: 'app-signalements',
  imports: [EnTetePage, AlerteErreur],
  templateUrl: './signalements.html',
})
export class Signalements {
  private readonly api = inject(SignalementsService);
  private readonly toasts = inject(ToastService);

  protected readonly LIBELLE_TYPE = LIBELLE_TYPE;
  protected readonly LIBELLE_STATUT = LIBELLE_STATUT;
  protected readonly TYPES = Object.keys(LIBELLE_TYPE) as TypePhenomene[];
  protected readonly heureLocale = heureLocale;

  protected readonly villes = signal<Ville[]>([]);
  protected readonly liste = signal<Signalement[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly envoiEnCours = signal(false);
  protected readonly villeId = signal(0);
  protected readonly type = signal<TypePhenomene>('PLUIE_FORTE');

  constructor() {
    this.api.villes().subscribe({
      next: (v) => {
        this.villes.set(v);
        if (v.length > 0) {
          this.villeId.set(v[0].id);
        }
      },
      error: (e) => this.erreur.set(enErreur(e)),
    });
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.api.liste().subscribe({
      next: (l) => {
        this.liste.set(l);
        this.chargement.set(false);
      },
      error: (e) => {
        this.erreur.set(enErreur(e));
        this.chargement.set(false);
      },
    });
  }

  protected nomVille(id: number): string {
    return this.villes().find((v) => v.id === id)?.name ?? (this.villes().length ? 'Ville inconnue' : '');
  }

  protected signaler(): void {
    if (this.villeId() === 0) {
      return;
    }
    this.envoiEnCours.set(true);
    this.api.creer(this.villeId(), this.type()).subscribe({
      next: () => {
        this.envoiEnCours.set(false);
        this.toasts.succes('Signalement envoyé, merci !');
        this.charger();
      },
      error: (e) => {
        this.envoiEnCours.set(false);
        this.toasts.erreur(enErreur(e).message);
      },
    });
  }

  protected voter(s: Signalement, valeur: ValeurVote): void {
    this.api.voter(s.id, valeur).subscribe({
      next: () => this.toasts.succes('Vote enregistré.'),
      error: (e) => this.toasts.erreur(enErreur(e).message),
    });
  }
}
