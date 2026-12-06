import { Routes } from '@angular/router';

// pages utilisateurs, sous /signalements
export const ms7FrontRoutes: Routes = [
  {
    path: '',
    title: 'Signalements - Climora',
    loadComponent: () => import('./front-office/signalements/signalements').then((m) => m.Signalements),
  },
];

// pages d'administration, sous /admin/signalements
export const ms7AdminRoutes: Routes = [
  {
    path: '',
    title: 'Signalements - Administration Climora',
    loadComponent: () => import('./back-office/moderation/moderation').then((m) => m.Moderation),
  },
];
