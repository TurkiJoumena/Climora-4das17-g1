import { Injectable, signal } from '@angular/core';

export interface ActionToast {
  libelle: string;
  executer: () => void;
}

export interface Toast {
  id: number;
  type: 'succes' | 'erreur';
  texte: string;
  action?: ActionToast;
}

// petits messages en bas a droite apres une action (ajout, suppression...)
@Injectable({ providedIn: 'root' })
export class ToastService {
  private compteur = 0;
  readonly liste = signal<Toast[]>([]);

  succes(texte: string, action?: ActionToast): void {
    this.ajouter({ id: ++this.compteur, type: 'succes', texte, action });
  }

  erreur(texte: string): void {
    this.ajouter({ id: ++this.compteur, type: 'erreur', texte });
  }

  fermer(id: number): void {
    this.liste.update((toasts) => toasts.filter((t) => t.id !== id));
  }

  private ajouter(toast: Toast): void {
    this.liste.update((toasts) => [...toasts, toast]);
    setTimeout(() => this.fermer(toast.id), 6000);
  }
}
