import { HttpErrorResponse } from '@angular/common/http';

// format des erreurs renvoyees par les microservices (GlobalExceptionHandler)
export interface ApiErreur {
  statut: number;
  message: string;
  horodatage?: string;
}

export function versApiErreur(erreur: unknown): ApiErreur {
  if (!(erreur instanceof HttpErrorResponse)) {
    return { statut: -1, message: 'Une erreur inattendue est survenue.' };
  }

  const corps = erreur.error;
  if (corps && typeof corps === 'object') {
    // format spring : { statut, message, horodatage }
    if (typeof corps.message === 'string') {
      return {
        statut: typeof corps.statut === 'number' ? corps.statut : erreur.status,
        message: corps.message,
        horodatage: corps.horodatage,
      };
    }
    // format django rest framework (MS7) : { detail }
    if (typeof corps.detail === 'string') {
      return { statut: erreur.status, message: corps.detail };
    }
  }

  switch (erreur.status) {
    case 0:
      return { statut: 0, message: 'Le serveur ne répond pas. Vérifiez que la Gateway (port 8080) est démarrée.' };
    case 404:
      return { statut: 404, message: 'Ressource introuvable.' };
    case 503:
      return {
        statut: 503,
        message: "Le service demandé ne répond pas. Vérifiez qu'il est démarré et inscrit dans Eureka.",
      };
    default:
      return { statut: erreur.status, message: `La requête a échoué (code ${erreur.status}).` };
  }
}
