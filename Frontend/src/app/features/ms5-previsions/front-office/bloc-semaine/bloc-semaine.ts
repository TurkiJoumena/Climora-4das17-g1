import { Component, inject } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { Icone } from '@shared/ui/icone/icone';
import { PrevisionCourante } from '../../prevision-courante';
import { ICONE, LIBELLE, degres, jourCourt } from '../../previsions.utils';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-semaine',
  imports: [RouterLink, AlerteErreur, Icone],
  templateUrl: './bloc-semaine.html',
  styles: `
    .semaine { list-style: none; margin: 0; padding: 0; }
    .semaine__jour {
      display: grid;
      grid-template-columns: 7rem 1.5rem 1fr auto 3.5rem;
      align-items: center;
      gap: 0.75rem;
      padding: 0.5rem 0;
      border-bottom: 1px solid var(--c-bordure, #e5e7eb);
    }
    .semaine__jour:last-child { border-bottom: 0; }
    .semaine__temp { white-space: nowrap; }
  `,
})
export class BlocSemaine {
  protected readonly p = inject(PrevisionCourante);
  protected readonly ICONE = ICONE;
  protected readonly LIBELLE = LIBELLE;
  protected readonly degres = degres;
  protected readonly jourCourt = jourCourt;
}
