import { Component, computed, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { ApiErreur } from '../../../../core/api/api-erreur';
import { Session } from '../../../../core/auth/session';
import { AlerteErreur } from '../../../../shared/ui/alerte-erreur/alerte-erreur';
import { Icone } from '../../../../shared/ui/icone/icone';
import { TypeActivite } from '../../models/type-activite';
import { TypeActiviteService } from '../../services/type-activite.service';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-meilleur-moment',
  imports: [RouterLink, AlerteErreur, Icone],
  templateUrl: './bloc-meilleur-moment.html',
  styleUrl: './bloc-meilleur-moment.scss',
})
export class BlocMeilleurMoment {
  private readonly service = inject(TypeActiviteService);
  protected readonly session = inject(Session);
  readonly types = signal<TypeActivite[]>([]);
  readonly chargement = signal(true);
  readonly erreur = signal<ApiErreur | null>(null);
  readonly apercu = computed(() => this.types().slice(0, 3));
  readonly autresTypes = computed(() => Math.max(0, this.types().length - this.apercu().length));

  constructor() {
    this.service.lister().subscribe({
      next: (types) => {
        this.types.set(types);
        this.chargement.set(false);
      },
      error: (erreur: ApiErreur) => {
        this.erreur.set(erreur);
        this.chargement.set(false);
      },
    });
  }
}
