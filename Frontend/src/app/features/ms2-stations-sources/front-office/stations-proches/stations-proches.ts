import { Component } from '@angular/core';

import { AFaire } from '@shared/ui/a-faire/a-faire';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

@Component({
  selector: 'app-stations-proches',
  imports: [EnTetePage, AFaire],
  templateUrl: './stations-proches.html',
})
export class StationsProches {}
