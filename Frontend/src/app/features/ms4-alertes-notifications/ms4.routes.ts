import { Routes } from '@angular/router';

// pages utilisateurs, sous /notifications
export const ms4FrontRoutes: Routes = [
  {
    path: '',
    title: 'Notifications - Climora',
    loadComponent: () =>
      import('./front-office/mes-notifications/mes-notifications').then((m) => m.MesNotifications),
  },
  {
    path: 'regles',
    title: "Mes règles d'alerte - Climora",
    loadComponent: () => import('./front-office/regles/regles').then((m) => m.Regles),
  },
];