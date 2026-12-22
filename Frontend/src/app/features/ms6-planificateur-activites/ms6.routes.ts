import { Routes } from '@angular/router';

// pages utilisateurs, sous /activites
export const ms6FrontRoutes: Routes = [
  {
    path: '',
    title: 'Activités - Climora',
    loadComponent: () => import('./front-office/activites/activites').then((m) => m.Activites),
  },
];

// pages d'administration, sous /admin/types-activites
export const ms6AdminRoutes: Routes = [
  {
    path: '',
    title: 'Types d\'activités - Administration Climora',
    loadComponent: () => import('./back-office/types-activites/types-activites').then((m) => m.TypesActivites),
  },
];
