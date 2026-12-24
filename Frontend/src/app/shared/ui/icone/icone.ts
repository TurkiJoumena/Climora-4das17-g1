import { Component, computed, input } from '@angular/core';

// traits des icones (grille 24 x 24), pour en ajouter une : un nom et ses chemins svg
const ICONES: Record<string, string[]> = {
  recherche: ['M4 11a7 7 0 1 0 14 0a7 7 0 1 0-14 0', 'm20 20-3.5-3.5'],
  cloche: ['M6 16v-5a6 6 0 0 1 12 0v5l2 2H4z', 'M10 20a2 2 0 0 0 4 0'],
  utilisateur: ['M8 8a4 4 0 1 0 8 0a4 4 0 1 0-8 0', 'M4 21a8 8 0 0 1 16 0'],
  'chevron-bas': ['m6 9 6 6 6-6'],
  'chevron-gauche': ['m15 6-6 6 6 6'],
  plus: ['M12 5v14M5 12h14'],
  crayon: ['M4 20h4L19 9l-4-4L4 16z', 'm13.5 6.5 4 4'],
  poubelle: ['M4 7h16M10 11v6M14 11v6M6 7l1 13h10l1-13M9 7V4h6v3'],
  coche: ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0', 'm8 12.5 2.5 2.5L16 9.5'],
  croix: ['M6 6l12 12M18 6 6 18'],
  alerte: ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0', 'M12 7.5v5.5M12 16.5v.5'],
  info: ['M3 12a9 9 0 1 0 18 0a9 9 0 1 0-18 0', 'M12 11v5.5M12 7.5v.5'],
  soleil: [
    'M8 12a4 4 0 1 0 8 0a4 4 0 1 0-8 0',
    'M12 2.5v2M12 19.5v2M2.5 12h2M19.5 12h2M5.3 5.3l1.4 1.4M17.3 17.3l1.4 1.4M5.3 18.7l1.4-1.4M17.3 6.7l1.4-1.4',
  ],
  'soleil-nuage': [
    'M5.5 9a3.5 3.5 0 1 0 7 0a3.5 3.5 0 1 0-7 0',
    'M9 2.5V4M2.5 9H4M4.4 4.4l1 1M13.6 4.4l-1 1',
    'M8.5 20h8.5a3.8 3.8 0 0 0 .4-7.6 5 5 0 0 0-9.5 1.3 3.2 3.2 0 0 0 .6 6.3z',
  ],
  nuage: ['M7 18h10a4 4 0 0 0 .5-8A6 6 0 0 0 6 11a3.5 3.5 0 0 0 1 7z'],
  pluie: ['M7 15h10a4 4 0 0 0 .5-8A6 6 0 0 0 6 8a3.5 3.5 0 0 0 1 7z', 'M9 18l-1 3M13 18l-1 3M17 18l-1 3'],
  lune: ['M20 14.5A8 8 0 1 1 9.5 4a6.5 6.5 0 0 0 10.5 10.5z'],
  vent: ['M3 8h11a3 3 0 1 0-3-3M3 12h15a3 3 0 1 1-3 3M3 16h7'],
  goutte: ['M12 3s6 6.5 6 11a6 6 0 0 1-12 0c0-4.5 6-11 6-11z'],
  vagues: [
    'M2 15c2.5 0 2.5-2 5-2s2.5 2 5 2 2.5-2 5-2 2.5 2 5 2M2 19c2.5 0 2.5-2 5-2s2.5 2 5 2 2.5-2 5-2 2.5 2 5 2M7 9a5 5 0 0 1 10 0',
  ],
  brouillard: ['M3 9h18M5 13h14M3 17h18'],
  epingle: ['M12 21s-7-6.2-7-11.5a7 7 0 0 1 14 0C19 14.8 12 21 12 21z', 'M9.5 9.5a2.5 2.5 0 1 0 5 0a2.5 2.5 0 1 0-5 0'],
  antenne: [
    'M10 10a2 2 0 1 0 4 0a2 2 0 1 0-4 0',
    'M12 12v9M8.5 6.5a5 5 0 0 0 0 7M15.5 6.5a5 5 0 0 1 0 7M5.6 3.6a9 9 0 0 0 0 12.8M18.4 3.6a9 9 0 0 1 0 12.8',
  ],
  calendrier: ['M5 4.5h14a2 2 0 0 1 2 2V19a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V6.5a2 2 0 0 1 2-2z', 'M3 9.5h18M8 2.5v4M16 2.5v4'],
  montagne: ['M2.5 20 9 8.5l4 6.5 2.5-3.5L21.5 20z'],
  drapeau: ['M5 21V4h11l-2 4 2 4H5'],
};

export const NOMS_ICONES = Object.keys(ICONES);

@Component({
  selector: 'app-icone',
  template: `
    <svg
      [attr.width]="taille()"
      [attr.height]="taille()"
      viewBox="0 0 24 24"
      fill="none"
      stroke="currentColor"
      stroke-width="1.8"
      stroke-linecap="round"
      stroke-linejoin="round"
      aria-hidden="true"
    >
      @for (trace of traces(); track $index) {
        <path [attr.d]="trace" />
      }
    </svg>
  `,
  host: { style: 'display: inline-flex; flex: none' },
})
export class Icone {
  readonly nom = input.required<string>();
  readonly taille = input(20);

  protected readonly traces = computed(() => ICONES[this.nom()] ?? []);
}
