import { HttpErrorResponse } from '@angular/common/http';

export function messageErreur(e: HttpErrorResponse): string {
  switch (e.status) {
    case 0: return 'Service alertes injoignable.';
    case 400: return e.error?.message ?? 'Données invalides.';
    case 401: return 'Non connecté : token manquant ou expiré.';
    case 403: return 'Accès refusé : rôle USER requis.';
    case 404: return 'Élément introuvable.';
    case 409: return 'Cet élément existe déjà.';
    case 503: return 'Service indisponible.';
    default: return e.error?.message ?? 'Erreur inattendue.';
  }
}