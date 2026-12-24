export type VerdictEvaluation = 'FAVORABLE' | 'RISQUE' | 'DECONSEILLE';

export interface Evaluation {
  id: number;
  score: number;
  verdict: VerdictEvaluation;
  dateEvaluation: string;
  activiteId: number;
  pointsTempMin?: number;
  pointsTempMax?: number;
  pointsProbabilitePluie?: number;
  tempMin?: number;
  tempMax?: number;
  probabilitePluie?: number;
}
