// formes des donnees echangees avec ms2, memes noms que les dto java

export type StatutSource = 'ACTIVE' | 'DISPONIBLE' | 'DEGRADEE' | 'DESACTIVEE';
export type StatutStation = 'EN_SERVICE' | 'MAINTENANCE' | 'HORS_SERVICE';
export type TypeDonnees = 'OBSERVATION' | 'PREVISION';
export type ModeAcces = 'STATION' | 'COORDONNEES';

export interface Station {
  id: number;
  nom: string;
  codeExterne: string;
  latitude: number;
  longitude: number;
  statut: StatutStation;
  sourceId: number;
  // ville la plus proche, donnee par ms1 apres la creation de la station
  villeNom?: string | null;
}

export interface Source {
  id: number;
  nom: string;
  urlApi: string;
  urlTest: string;
  typeDonnees: TypeDonnees;
  modeAcces: ModeAcces;
  priorite: number;
  statut: StatutSource;
  stations: Station[];
}

export interface StationProche {
  id: number;
  nom: string;
  codeExterne: string;
  latitude: number;
  longitude: number;
  sourceId: number;
  distanceKm: number;
}

// ville telle que ms1 la renvoie, avec les noms de son json
export interface Ville {
  id: number;
  name: string;
  country: string;
  latitude: number;
  longitude: number;
}

// reponse de /api/stations/proches/ville/{villeId}
export interface StationsVille {
  ville: Ville;
  stations: StationProche[];
}

export interface Verification {
  id: number;
  dateVerification: string;
  disponible: boolean;
  tempsReponseMs: number;
}

export interface SourceRequest {
  nom: string;
  urlApi: string;
  urlTest: string;
  typeDonnees: TypeDonnees;
  modeAcces: ModeAcces;
  priorite: number;
}

export interface SourceUpdateRequest {
  nom: string;
  urlApi: string;
  urlTest: string;
  priorite: number;
  statut?: StatutSource;
}

export interface StationRequest {
  nom: string;
  codeExterne: string;
  latitude: number;
  longitude: number;
}
