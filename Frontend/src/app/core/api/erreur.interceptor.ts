import { HttpInterceptorFn } from '@angular/common/http';
import { catchError, throwError } from 'rxjs';

import { versApiErreur } from './api-erreur';

// toutes les erreurs http arrivent dans les pages au format ApiErreur
export const erreurInterceptor: HttpInterceptorFn = (req, next) =>
  next(req).pipe(catchError((erreur) => throwError(() => versApiErreur(erreur))));
