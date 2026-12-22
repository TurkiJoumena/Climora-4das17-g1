import { Injectable, signal } from '@angular/core';

const CLE = 'climora.villeId';

function lire(): number {
  try {
    const v = Number(localStorage.getItem(CLE));
    return v > 0 ? v : 1;
  } catch {
    return 1;
  }
}

@Injectable({ providedIn: 'root' })
export class VilleChoisie {
  readonly id = signal(lire());

  choisir(id: number): void {
    this.id.set(id);
    try {
      localStorage.setItem(CLE, String(id));
    } catch {
      // stockage indisponible : on garde la valeur en mémoire
    }
  }
}
