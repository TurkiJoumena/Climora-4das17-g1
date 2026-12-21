import { Component, input } from '@angular/core';

// titre de page, description et boutons d'action a droite (contenu projete)
@Component({
  selector: 'app-en-tete-page',
  template: `
    <div class="en-tete-page">
      <div>
        <h1>{{ titre() }}</h1>
        @if (description()) {
          <p class="en-tete-page__description">{{ description() }}</p>
        }
      </div>
      <div class="en-tete-page__actions"><ng-content /></div>
    </div>
  `,
})
export class EnTetePage {
  readonly titre = input.required<string>();
  readonly description = input<string>();
}
