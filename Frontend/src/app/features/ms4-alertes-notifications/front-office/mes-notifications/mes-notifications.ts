import { Component } from '@angular/core';

import { AFaire } from '@shared/ui/a-faire/a-faire';
import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';

@Component({
  selector: 'app-mes-notifications',
  imports: [EnTetePage, AFaire],
  templateUrl: './mes-notifications.html',
})
export class MesNotifications {}
