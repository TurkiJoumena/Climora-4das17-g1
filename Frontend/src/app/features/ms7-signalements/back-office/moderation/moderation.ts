import { Component, inject, signal } from '@angular/core';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { ApiErreur } from '../../../../core/api/api-erreur';
import { ToastService } from '../../../../core/toasts/toast.service';
import {
  ActionModeration,
  LIBELLE_STATUT,
  LIBELLE_TYPE,
  Signalement,
  SignalementsService,
  Ville,
  enErreur,
  heureLocale,
} from '../../signalements.service';

@Component({
  selector: 'app-moderation',
  imports: [EnTetePage, AlerteErreur],
  templateUrl: './moderation.html',
})
export class Moderation {
  private readonly api = inject(SignalementsService);
  private readonly toasts = inject(ToastService);

  protected readonly LIBELLE_TYPE = LIBELLE_TYPE;
  protected readonly LIBELLE_STATUT = LIBELLE_STATUT;
  protected readonly heureLocale = heureLocale;

  protected readonly villes = signal<Ville[]>([]);
  protected readonly liste = signal<Signalement[]>([]);
  protected readonly chargement = signal(true);
  protected readonly erreur = signal<ApiErreur | null>(null);
  protected readonly enCours = signal<number | null>(null);

  constructor() {
    this.api.villes().subscribe({
      next: (v) => this.villes.set(v),
      error: (e) => this.erreur.set(enErreur(e)),
    });
    this.charger();
  }

  protected charger(): void {
    this.chargement.set(true);
    this.erreur.set(null);
    this.api.liste().subscribe({
      next: (l) => {
        // les signalements en attente d'abord
        const ordre = (s: Signalement) => (s.statut === 'EN_ATTENTE' ? 0 : 1);
        this.liste.set([...l].sort((a, b) => ordre(a) - ordre(b) || b.id - a.id));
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

  protected moderer(s: Signalement, action: ActionModeration): void {
    this.enCours.set(s.id);
    this.api.moderer(s.id, action).subscribe({
      next: () => {
        this.enCours.set(null);
        this.toasts.succes(action === 'VALIDER' ? 'Signalement validé.' : 'Signalement rejeté.');
        this.charger();
      },
      error: (e) => {
        this.enCours.set(null);
        this.toasts.erreur(enErreur(e).message);
      },
    });
  }
}
