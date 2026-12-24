import { DatePipe } from '@angular/common';
import { HttpErrorResponse } from '@angular/common/http';
import { Component, OnInit, computed, inject, signal } from '@angular/core';
import { FormsModule } from '@angular/forms';

import { EnTetePage } from '@shared/ui/en-tete-page/en-tete-page';
import { Ms4Api } from '../../data/ms4-api';
import { messageErreur } from '../../data/ms4-erreurs';
import { Notification } from '../../data/ms4.models';

@Component({
  selector: 'app-mes-notifications',
  imports: [EnTetePage, FormsModule, DatePipe],
  templateUrl: './mes-notifications.html',
  styleUrl: './mes-notifications.css',
})
export class MesNotifications implements OnInit {
  private readonly api = inject(Ms4Api);

  readonly notifications = signal<Notification[]>([]);
  readonly erreur = signal('');
  readonly info = signal('');
  readonly nonLues = computed(() => this.notifications().filter((n) => n.statut !== 'LUE').length);

  preference = { email: '', emailActif: false };
  private preferenceId?: string;
  private preferenceExiste = false;

  ngOnInit(): void {
    this.charger();
    this.chargerPreference();
  }

  charger(): void {
    this.api.listerNotifications().subscribe({
      next: (liste) => {
        const triees = [...liste].sort((a, b) => (b.dateEnvoi ?? '').localeCompare(a.dateEnvoi ?? ''));
        this.notifications.set(triees);
        this.erreur.set('');
      },
      error: (e: HttpErrorResponse) => this.erreur.set(messageErreur(e)),
    });
  }

  chargerPreference(): void {
    this.api.lirePreference().subscribe({
      next: (p) => {
        this.preference = { email: p.email ?? '', emailActif: p.emailActif };
        this.preferenceId = p.id;
        this.preferenceExiste = true;
      },
      error: () => {
        this.preferenceExiste = false; // pas encore de préférence : le formulaire en créera une
      },
    });
  }

  enregistrerPreference(): void {
    const requete = this.preferenceExiste
      ? this.api.modifierPreference({ id: this.preferenceId, userId: this.api.userId, ...this.preference })
      : this.api.creerPreference(this.preference);
    requete.subscribe({
      next: (p) => {
        this.preferenceId = p.id;
        this.preferenceExiste = true;
        this.erreur.set('');
        this.info.set('Préférences enregistrées.');
      },
      error: (e: HttpErrorResponse) => {
        this.info.set('');
        this.erreur.set(messageErreur(e));
      },
    });
  }

  marquerLue(n: Notification): void {
    this.api.marquerLue(n.id).subscribe({
      next: () => this.charger(),
      error: (e: HttpErrorResponse) => this.erreur.set(messageErreur(e)),
    });
  }

  supprimer(n: Notification): void {
    if (!confirm('Supprimer cette notification ?')) return;
    this.api.supprimerNotification(n.id).subscribe({
      next: () => this.charger(),
      error: (e: HttpErrorResponse) => this.erreur.set(messageErreur(e)),
    });
  }

  libelleStatut(n: Notification): string {
    if (n.statut === 'LUE') return 'Lue';
    if (n.statut === 'ECHEC') return "Échec d'envoi";
    return 'Non lue';
  }
}