import { TypeMesure } from './ms4.models';

export interface VilleMs1 {
  id: number;
  name: string;
}

const MOTS: [RegExp, string][] = [
  [/\bPLUIE_FORTE\b/g, 'pluie forte'],
  [/\bGRELE\b/g, 'grêle'],
  [/\bVENT_VIOLENT\b/g, 'vent violent'],
  [/\bAUTRE\b/g, 'autre phénomène'],
  [/\bTEMPERATURE\b/g, 'température'],
  [/\bVENT\b/g, 'vent'],
  [/\bFAVORABLE\b/g, 'favorable'],
  [/\bRISQUE\b/g, 'risquée'],
  [/\bDECONSEILLE\b/g, 'déconseillée'],
];

// les messages des services citent des numeros (ville, activite) : on montre les noms a la place
export function texteLisible(message: string | null | undefined, villes: VilleMs1[]): string | null | undefined {
  if (!message) {
    return message;
  }
  const nom = (id: string) => villes.find((v) => String(v.id) === id)?.name;
  let texte = message
    .replace(/\(ville (\d+)\)/g, (_, id: string) => (nom(id) ? `(${nom(id)})` : ''))
    .replace(/ pour la ville (\d+)/g, (_, id: string) => (nom(id) ? ` à ${nom(id)}` : ''))
    .replace(/l'activité \d+/g, 'votre activité');
  for (const [motif, mot] of MOTS) {
    texte = texte.replace(motif, mot);
  }
  return texte.replace(/\s+/g, ' ').trim();
}

export function libelleMesure(type: TypeMesure): string {
  return type === 'TEMPERATURE' ? 'Température' : 'Vent';
}

export function uniteMesure(type: TypeMesure): string {
  return type === 'TEMPERATURE' ? '°C' : 'km/h';
}
