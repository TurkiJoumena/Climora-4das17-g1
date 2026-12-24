import { Component } from '@angular/core';
import { AFaire } from '@shared/ui/a-faire/a-faire';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-villes-suivies',
  imports: [AFaire],
  templateUrl: './bloc-villes-suivies.html',
})
export class BlocVillesSuivies {}
