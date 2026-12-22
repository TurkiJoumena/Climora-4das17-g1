import { Component, input } from '@angular/core';

// emplacement laisse au responsable du microservice, a remplacer par le vrai contenu
@Component({
  selector: 'app-a-faire',
  template: `
    <section class="a-faire" [class.a-faire--compact]="compact()">
      <p class="a-faire__tete">
        <span class="badge badge-attention">À faire</span>
        <span>{{ responsable() }}</span>
      </p>
      <div class="a-faire__contenu"><ng-content /></div>
      @if (api()) {
        <p class="a-faire__api">API : <code>{{ api() }}</code></p>
      }
    </section>
  `,
})
export class AFaire {
  readonly responsable = input.required<string>();
  readonly api = input<string>();
  readonly compact = input(false);
}
