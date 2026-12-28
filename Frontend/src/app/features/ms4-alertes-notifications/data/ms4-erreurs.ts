import { ApiErreur } from '@core/api/api-erreur';

// les erreurs arrivent deja converties par l'intercepteur commun (statut, message)
export function messageErreur(e: ApiErreur): string {
  switch (e.statut) {
    case 401:
      return 'Connectez-vous pour gérer vos alertes.';
    case 403:
      return "Votre compte n'a pas accès aux alertes.";
    case 409:
      return 'Cet élément existe déjà.';
    default:
      return e.message;
  }
}
