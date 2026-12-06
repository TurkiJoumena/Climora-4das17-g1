import { Component } from '@angular/core';

import { AFaire } from '@shared/ui/a-faire/a-faire';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

@Component({
  selector: 'app-activites',
  imports: [EnTetePage, AFaire],
  templateUrl: './activites.html',
})
export class Activites {}
