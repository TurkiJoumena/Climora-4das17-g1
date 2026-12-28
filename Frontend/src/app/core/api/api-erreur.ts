import { HttpErrorResponse } from '@angular/common/http';

// format des erreurs renvoyees par les microservices (GlobalExceptionHandler)
export interface ApiErreur {
  statut: number;
  message: string;
  horodatage?: string;
}

// message pour l'utilisateur quand le service n'en donne pas un lisible (jamais de code affiche)
function messageParStatut(statut: number): string {
  switch (statut) {
    case 0:
      return 'Le serveur ne répond pas. Vérifiez votre connexion et réessayez.';
    case 400:
      return 'Les informations envoyées ne sont pas valides.';
    case 401:
      return 'Connectez-vous pour continuer.';
    case 403:
      return "Votre compte n'a pas accès à cette action.";
    case 404:
      return 'Élément introuvable.';
    case 409:
      return 'Cet élément existe déjà.';
    default:
      return statut >= 500
        ? 'Le service ne répond pas pour le moment. Réessayez dans un instant.'
        : 'Une erreur est survenue. Réessayez.';
  }
}

// un texte qui cite un numero interne (id, identifiant, uuid) n'est pas montre
const CITE_UN_NUMERO = /\b(id|identifiant|utilisateur|ville|prévision)\b\s*:?\s*[\w-]*\d|#\d|:\s*[\w-]*\d[\w-]*$/i;

function texteLisible(texte: unknown): string | null {
  if (typeof texte !== 'string') {
    return null;
  }
  const t = texte.trim();
  if (!t || t.length > 200 || t.startsWith('<') || t.startsWith('{') || CITE_UN_NUMERO.test(t)) {
    return null;
  }
  return t;
}

export function versApiErreur(erreur: unknown): ApiErreur {
  if (!(erreur instanceof HttpErrorResponse)) {
    return { statut: -1, message: 'Une erreur inattendue est survenue.' };
  }
  const statut = erreur.status;

  // une erreur 5xx vient d'une panne : message general, sans le detail technique du service
  const corps = statut >= 500 ? null : erreur.error;
  // spring { statut, message, horodatage }, problem details de ms7 { title, detail }, ou texte simple (ms6)
  const objet = corps && typeof corps === 'object' ? corps : null;
  const message = objet ? (texteLisible(objet.message) ?? texteLisible(objet.detail)) : texteLisible(corps);

  return {
    statut,
    message: message ?? messageParStatut(statut),
    horodatage: typeof objet?.horodatage === 'string' ? objet.horodatage : undefined,
  };
}
