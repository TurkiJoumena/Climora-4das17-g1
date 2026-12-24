export type TypeMesure = 'TEMPERATURE' | 'VENT';
export type CanalNotification = 'APPLICATION' | 'EMAIL';
export type StatutNotification = 'ENVOYEE' | 'ECHEC' | 'LUE';

export interface RegleAlerte {
  id?: string;
  userId: string;
  villeId: number;
  typeMesure: TypeMesure;
  seuil: number;
  active: boolean;
}

export interface AlerteResume {
  id?: string;
  origine?: string;
  message?: string;
  dateDeclenchement?: string;
}

export interface Notification {
  id: string;
  userId: string;
  canal: CanalNotification;
  statut: StatutNotification;
  dateEnvoi: string;
  alerte?: AlerteResume | null;
  alerteMessage?: string | null;
}

export interface PreferenceNotification {
  id?: string;
  userId: string;
  email: string;
  emailActif: boolean;
}