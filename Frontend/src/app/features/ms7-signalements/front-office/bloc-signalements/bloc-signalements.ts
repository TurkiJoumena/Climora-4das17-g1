import { Component } from '@angular/core';
import { RouterLink } from '@angular/router';

import { AFaire } from '@shared/ui/a-faire/a-faire';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-signalements',
  imports: [RouterLink, AFaire],
  templateUrl: './bloc-signalements.html',
})
export class BlocSignalements {}
