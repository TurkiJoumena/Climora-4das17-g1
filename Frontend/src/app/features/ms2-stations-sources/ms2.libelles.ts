import { ModeAcces, StatutSource, StatutStation, TypeDonnees } from './ms2.models';

// texte affiche et couleur du badge pour chaque valeur des enums de ms2

export const STATUTS_SOURCE: Record<StatutSource, { texte: string; badge: string }> = {
  ACTIVE: { texte: 'Active', badge: 'badge-succes' },
  DISPONIBLE: { texte: 'Disponible', badge: 'badge-info' },
  DEGRADEE: { texte: 'Dégradée', badge: 'badge-attention' },
  DESACTIVEE: { texte: 'Désactivée', badge: 'badge-neutre' },
};

export const STATUTS_STATION: Record<StatutStation, { texte: string; badge: string }> = {
  EN_SERVICE: { texte: 'En service', badge: 'badge-succes' },
  MAINTENANCE: { texte: 'Maintenance', badge: 'badge-attention' },
  HORS_SERVICE: { texte: 'Hors service', badge: 'badge-danger' },
};

export const TYPES: Record<TypeDonnees, string> = {
  OBSERVATION: 'Observation',
  PREVISION: 'Prévision',
};

export const MODES: Record<ModeAcces, string> = {
  STATION: 'Par station',
  COORDONNEES: 'Par coordonnées',
};
