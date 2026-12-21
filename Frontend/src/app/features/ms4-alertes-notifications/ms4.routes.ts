import { Routes } from '@angular/router';

// pages utilisateurs, sous /notifications
export const ms4FrontRoutes: Routes = [
  {
    path: '',
    title: 'Notifications - Climora',
    loadComponent: () => import('./front-office/mes-notifications/mes-notifications').then((m) => m.MesNotifications),
  },
];

// pages d'administration, sous /admin/regles
export const ms4AdminRoutes: Routes = [
  {
    path: '',
    title: 'Règles d\'alerte - Administration Climora',
    loadComponent: () => import('./back-office/regles/regles').then((m) => m.Regles),
  },
];
