import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

// cadre des pages utilisateurs (front office)
@Component({
  selector: 'app-front-layout',
  imports: [RouterOutlet],
  template: `
    <main id="contenu" class="conteneur page">
      <router-outlet />
    </main>
  `,
  host: { class: 'zone-page' },
})
export class FrontLayout {}
