import { Component, inject } from '@angular/core';

import { ApiErreur } from '@core/api/api-erreur';
import { ToastService } from '@core/toasts/toast.service';
import { AFaire } from '@shared/ui/a-faire/a-faire';
import { AlerteErreur } from '@shared/ui/alerte-erreur/alerte-erreur';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Icone, NOMS_ICONES } from '@shared/ui/icone/icone';
import { EXEMPLES } from './exemples';

// page de reference pour l'equipe : chaque element commun avec son code
@Component({
  selector: 'app-guide',
  imports: [EnTetePage, AFaire, AlerteErreur, Icone],
  templateUrl: './guide.html',
  styleUrl: './guide.scss',
})
export class Guide {
  private readonly toasts = inject(ToastService);

  protected readonly code = EXEMPLES;
  protected readonly icones = NOMS_ICONES;

  protected readonly couleurs = [
    { nom: '--c-primaire', valeur: '#1b3fa0', usage: 'Boutons, liens, élément actif' },
    { nom: '--c-soleil', valeur: '#f6c343', usage: 'Soleil, touches de couleur' },
    { nom: '--c-encre', valeur: '#14213d', usage: 'Texte' },
    { nom: '--c-texte-doux', valeur: '#56627a', usage: 'Texte secondaire' },
    { nom: '--c-fond-doux', valeur: '#f3f6fb', usage: 'Blocs, en-têtes de tableau' },
    { nom: '--c-bord', valeur: '#e1e7f0', usage: 'Bordures' },
    { nom: '--c-mer', valeur: '#117a74', usage: 'Activités, conditions favorables' },
    { nom: '--c-danger', valeur: '#b42318', usage: 'Erreurs, suppression' },
  ];

  protected readonly erreurExemple: ApiErreur = {
    statut: 409,
    message: 'Une source nommée « Open-Meteo » existe déjà.',
    horodatage: '2026-12-06T20:15:03',
  };

  montrerSucces(): void {
    this.toasts.succes('Source ajoutée.', {
      libelle: 'Annuler',
      executer: () => this.toasts.succes('Ajout annulé.'),
    });
  }

  montrerErreur(): void {
    this.toasts.erreur("La source n'a pas été ajoutée.");
  }
}
