import { Component } from '@angular/core';
import { AFaire } from '@shared/ui/a-faire/a-faire';

// bloc affiche sur la page d'accueil
@Component({
  selector: 'app-bloc-station',
  imports: [AFaire],
  templateUrl: './bloc-station.html',
})
export class BlocStation {}
