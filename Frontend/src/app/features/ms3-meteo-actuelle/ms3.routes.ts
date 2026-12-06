import { Routes } from '@angular/router';

// pages utilisateurs, sous /meteo
export const ms3FrontRoutes: Routes = [
  {
    path: '',
    title: 'Météo actuelle - Climora',
    loadComponent: () => import('./front-office/meteo-detail/meteo-detail').then((m) => m.MeteoDetail),
  },
];

// pages d'administration, sous /admin/collectes
export const ms3AdminRoutes: Routes = [
  {
    path: '',
    title: 'Collectes - Administration Climora',
    loadComponent: () => import('./back-office/collectes/collectes').then((m) => m.Collectes),
  },
];
