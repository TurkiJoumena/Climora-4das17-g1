export type StatutActivite = 'PLANIFIEE' | 'COMPROMISE' | 'ANNULEE';

export interface ActivitePlanifiee {
  id: number;
  villeId: number;
  date: string;
  statut: StatutActivite;
  typeActiviteId: number;
  typeActiviteNom: string;
  evaluations: import('./evaluation').Evaluation[];
}

export interface PlanifierActivitePayload {
  villeId: number;
  date: string;
  typeActiviteId: number;
}
