import { Condition } from './previsions.service';
import { ApiErreur, versApiErreur } from '../../core/api/api-erreur';

export function enErreur(e: unknown): ApiErreur {
  const x = e as Partial<ApiErreur> | null;
  return x && typeof x.statut === 'number' && typeof x.message === 'string' ? (x as ApiErreur) : versApiErreur(e);
}
export const LIBELLE: Record<Condition, string> = {
  ENSOLEILLE: 'Ensoleillé',
  NUAGEUX: 'Nuageux',
  PLUIE: 'Pluie',
  ORAGE: 'Orage',
};

export const ICONE: Record<Condition, string> = {
  ENSOLEILLE: 'soleil',
  NUAGEUX: 'nuage',
  PLUIE: 'pluie',
  ORAGE: 'vent',
};

function enDate(iso: string): Date {
  const [a, m, j] = iso.split('-').map(Number);
  return new Date(a, m - 1, j);
}

export function jourCourt(iso: string): string {
  return new Intl.DateTimeFormat('fr-FR', { weekday: 'short', day: 'numeric', month: 'short' }).format(enDate(iso));
}

export function jourLong(iso: string): string {
  return new Intl.DateTimeFormat('fr-FR', { weekday: 'long', day: 'numeric', month: 'long' }).format(enDate(iso));
}

export function heureLocale(iso: string): string {
  return new Intl.DateTimeFormat('fr-FR', { dateStyle: 'medium', timeStyle: 'short' }).format(new Date(iso));
}

export function aujourdhuiIso(): string {
  const d = new Date();
  return `${d.getFullYear()}-${String(d.getMonth() + 1).padStart(2, '0')}-${String(d.getDate()).padStart(2, '0')}`;
}

export function degres(n: number | null): string {
  return n == null ? '–' : `${Math.round(n)}°`;
}
