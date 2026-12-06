import { Routes } from '@angular/router';

// pages utilisateurs, sous /previsions
export const ms5FrontRoutes: Routes = [
  {
    path: '',
    title: 'Prévisions - Climora',
    loadComponent: () => import('./front-office/previsions/previsions').then((m) => m.Previsions),
  },
];

// pages d'administration, sous /admin/previsions
export const ms5AdminRoutes: Routes = [
  {
    path: '',
    title: 'Prévisions - Administration Climora',
    loadComponent: () => import('./back-office/suivi-previsions/suivi-previsions').then((m) => m.SuiviPrevisions),
  },
];
