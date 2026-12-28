import { Component, inject } from '@angular/core';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { Icone } from '@shared/ui/icone/icone';
import { PrevisionCourante } from '../../prevision-courante';
import { ICONE, LIBELLE, degres } from '../../previsions.utils';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-aujourdhui',
  imports: [AlerteErreur, Icone],
  templateUrl: './bloc-aujourdhui.html',
  styles: `
    .aujourdhui { display: flex; align-items: center; gap: 1rem; }
    .aujourdhui__temp { font-size: 2.5rem; font-weight: 600; line-height: 1; margin: 0 0 0.25rem; }
    .aujourdhui p { margin: 0; }
  `,
})
export class BlocAujourdhui {
  protected readonly p = inject(PrevisionCourante);
  protected readonly ICONE = ICONE;
  protected readonly LIBELLE = LIBELLE;
  protected readonly degres = degres;
}
