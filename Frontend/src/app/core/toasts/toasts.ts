import { Component, inject } from '@angular/core';

import { Icone } from '../../shared/ui/icone/icone';
import { ToastService } from './toast.service';

@Component({
  selector: 'app-toasts',
  imports: [Icone],
  template: `
    <div class="toasts" aria-live="polite">
      @for (toast of service.liste(); track toast.id) {
        <div class="toast" [class.toast--erreur]="toast.type === 'erreur'" role="status">
          <app-icone [nom]="toast.type === 'erreur' ? 'alerte' : 'coche'" [taille]="22" class="toast__icone" />
          <p class="toast__texte">{{ toast.texte }}</p>
          @if (toast.action; as action) {
            <button type="button" class="toast__action" (click)="action.executer(); service.fermer(toast.id)">
              {{ action.libelle }}
            </button>
          }
          <button type="button" class="toast__fermer" aria-label="Fermer le message" (click)="service.fermer(toast.id)">
            <app-icone nom="croix" [taille]="18" />
          </button>
        </div>
      }
    </div>
  `,
  styles: `
    .toasts {
      position: fixed;
      right: 24px;
      bottom: 24px;
      z-index: 40;
      display: flex;
      flex-direction: column;
      gap: 10px;
      max-width: min(440px, calc(100vw - 48px));
    }

    .toast {
      display: flex;
      align-items: center;
      gap: 12px;
      padding: 10px 8px 10px 18px;
      border-radius: 18px;
      background: var(--c-encre);
      color: #ffffff;
      box-shadow: 0 10px 30px rgba(20, 33, 61, 0.28);
    }

    .toast__icone {
      color: #7fd8b0;
    }

    .toast--erreur .toast__icone {
      color: #ffb4a8;
    }

    .toast__texte {
      flex: 1;
      font-size: 15px;
    }

    .toast__action,
    .toast__fermer {
      min-width: 44px;
      min-height: 44px;
      padding: 0 10px;
      border: 0;
      border-radius: var(--rayon-pilule);
      background: transparent;
      color: #ffffff;
      font: inherit;
      font-size: 15px;
      font-weight: 600;
      cursor: pointer;
    }

    .toast__action {
      text-decoration: underline;
    }

    .toast__fermer {
      display: grid;
      place-items: center;
      color: #c9d3e6;
    }
  `,
})
export class Toasts {
  protected readonly service = inject(ToastService);
}
