import { Component } from '@angular/core';

import { AFaire } from '@shared/ui/a-faire/a-faire';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

@Component({
  selector: 'app-types-activites',
  imports: [EnTetePage, AFaire],
  templateUrl: './types-activites.html',
})
export class TypesActivites {}
