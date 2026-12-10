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
