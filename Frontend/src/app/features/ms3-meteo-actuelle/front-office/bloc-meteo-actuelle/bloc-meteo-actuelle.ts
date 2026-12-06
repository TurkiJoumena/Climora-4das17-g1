import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Icone } from '@shared/ui/icone/icone';

// bloc principal de la page d'accueil, en forme d'arche
@Component({
  selector: 'app-bloc-meteo-actuelle',
  imports: [RouterLink, Icone],
  templateUrl: './bloc-meteo-actuelle.html',
  styleUrl: './bloc-meteo-actuelle.scss',
})
export class BlocMeteoActuelle {}
