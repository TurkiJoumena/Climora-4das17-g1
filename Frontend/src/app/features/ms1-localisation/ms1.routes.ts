import { Routes } from '@angular/router';

// pages utilisateurs, sous /villes
export const ms1FrontRoutes: Routes = [
  {
    path: '',
    title: 'Mes villes - Climora',
    loadComponent: () => import('./front-office/mes-villes/mes-villes').then((m) => m.MesVilles),
  },
];

// pages d'administration, sous /admin/villes
export const ms1AdminRoutes: Routes = [
  {
    path: '',
    title: 'Villes - Administration Climora',
    loadComponent: () => import('./back-office/villes/villes').then((m) => m.Villes),
  },
];
