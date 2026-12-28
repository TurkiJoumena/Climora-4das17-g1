export interface TypeActivite {
  id: number;
  nom: string;
  tempMin: number | null;
  tempMax: number | null;
  probabilitePluieMax: number | null;
}

export type TypeActivitePayload = Omit<TypeActivite, 'id'>;
