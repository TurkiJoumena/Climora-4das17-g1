import { formatDate } from '@angular/common';
import { Component, LOCALE_ID, computed, inject, input } from '@angular/core';

import { ApiErreur } from '../../../core/api/api-erreur';
import { Icone } from '../icone/icone';

// affiche une ApiErreur : titre, message du microservice, code et heure
@Component({
  selector: 'app-alerte-erreur',
  imports: [Icone],
  template: `
    <div class="alerte-erreur" role="alert">
      <app-icone nom="alerte" [taille]="22" class="alerte-erreur__icone" />
      <div>
        <p class="alerte-erreur__titre">{{ titre() }}</p>
        <p class="alerte-erreur__message">{{ erreur().message }}</p>
        @if (detail()) {
          <p class="alerte-erreur__detail">{{ detail() }}</p>
        }
      </div>
    </div>
  `,
})
export class AlerteErreur {
  private readonly locale = inject(LOCALE_ID);

  readonly erreur = input.required<ApiErreur>();
  readonly titre = input("L'opération n'a pas abouti");

  protected readonly detail = computed(() => {
    const { statut, horodatage } = this.erreur();
    if (statut <= 0) {
      return '';
    }
    if (!horodatage) {
      return `Erreur ${statut}`;
    }
    try {
      return `Erreur ${statut}, le ${formatDate(horodatage, "d MMMM y 'à' HH 'h' mm", this.locale)}`;
    } catch {
      return `Erreur ${statut}`;
    }
  });
}
