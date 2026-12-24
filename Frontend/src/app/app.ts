import { Component } from '@angular/core';
import { RouterOutlet } from '@angular/router';

import { EnTete } from './core/layout/en-tete/en-tete';
import { PiedDePage } from './core/layout/pied-de-page/pied-de-page';
import { Toasts } from './core/toasts/toasts';

@Component({
  selector: 'app-root',
  imports: [RouterOutlet, EnTete, PiedDePage, Toasts],
  template: `
    <a class="lien-evitement" href="#contenu">Aller au contenu</a>
    <app-en-tete />
    <router-outlet />
    <app-pied-de-page />
    <app-toasts />
  `,
  host: { style: 'display: flex; flex-direction: column; min-height: 100vh' },
})
export class App {}
