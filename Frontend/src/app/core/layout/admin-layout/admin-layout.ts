import { Component } from '@angular/core';
import { RouterLink, RouterLinkActive, RouterOutlet } from '@angular/router';

import { MENU_ADMIN } from '../../navigation';

// cadre des pages d'administration (back office) avec les onglets
@Component({
  selector: 'app-admin-layout',
  imports: [RouterOutlet, RouterLink, RouterLinkActive],
  template: `
    <div class="bandeau">
      <nav class="conteneur onglets" aria-label="Administration">
        @for (lien of onglets; track lien.chemin) {
          <a [routerLink]="lien.chemin" routerLinkActive="actif" ariaCurrentWhenActive="page">{{ lien.libelle }}</a>
        }
      </nav>
    </div>
    <main id="contenu" class="conteneur page">
      <router-outlet />
    </main>
  `,
  styles: `
    .bandeau {
      border-bottom: 1px solid var(--c-bord);
      background: var(--c-fond-doux);
    }

    .onglets {
      display: flex;
      flex-wrap: wrap;
      gap: 0 28px;
      font-size: 15px;
    }

    .onglets a {
      display: inline-flex;
      align-items: center;
      min-height: 48px;
      color: var(--c-encre);
      text-decoration: none;
    }

    .onglets a:hover {
      color: var(--c-primaire);
    }

    .onglets a.actif {
      color: var(--c-primaire);
      font-weight: 600;
      box-shadow: inset 0 -2px 0 var(--c-primaire);
    }
  `,
  host: { class: 'zone-page' },
})
export class AdminLayout {
  protected readonly onglets = MENU_ADMIN;
}
