import { DatePipe } from '@angular/common';
import { Component, OnInit, inject, signal } from '@angular/core';
import { RouterLink } from '@angular/router';

import { Ms4Api } from '../../data/ms4-api';
import { Notification } from '../../data/ms4.models';

// bloc affiché sur la page d'accueil
@Component({
  selector: 'app-bloc-alerte',
  imports: [DatePipe, RouterLink],
  templateUrl: './bloc-alerte.html',
  styleUrl: './bloc-alerte.css',
})
export class BlocAlerte implements OnInit {
  private readonly api = inject(Ms4Api);

  readonly alerte = signal<Notification | null>(null);

  ngOnInit(): void {
    this.api.listerNotifications().subscribe({
      next: (liste) => {
        const nonLues = liste
          .filter((n) => n.canal === 'APPLICATION' && n.statut !== 'LUE')
          .sort((a, b) => (b.dateEnvoi ?? '').localeCompare(a.dateEnvoi ?? ''));
        this.alerte.set(nonLues[0] ?? null);
      },
      error: () => this.alerte.set(null), // l'accueil ne doit jamais casser à cause des alertes
    });
  }
}