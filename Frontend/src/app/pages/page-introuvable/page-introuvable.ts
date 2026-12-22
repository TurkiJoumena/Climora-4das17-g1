import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

@Component({
  selector: 'app-page-introuvable',
  imports: [RouterLink, EnTetePage],
  template: `
    <app-en-tete-page
      titre="Page introuvable"
      description="L'adresse demandée ne correspond à aucune page de Climora."
    />
    <p><a routerLink="/" class="btn btn-primaire">Retour à l'accueil</a></p>
  `,
})
export class PageIntrouvable {}
