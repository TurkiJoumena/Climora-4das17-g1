import { Routes } from '@angular/router';

// pages utilisateurs, sous /stations
export const ms2FrontRoutes: Routes = [
  {
    path: '',
    title: 'Stations près de moi - Climora',
    loadComponent: () => import('./front-office/stations-proches/stations-proches').then((m) => m.StationsProches),
  },
];

// pages d'administration, sous /admin/sources
export const ms2AdminRoutes: Routes = [
  {
    path: '',
    title: 'Sources et stations - Administration Climora',
    loadComponent: () => import('./back-office/sources/sources').then((m) => m.Sources),
  },
];
