import { Routes } from '@angular/router';

// pages utilisateurs, sous /stations
export const ms2FrontRoutes: Routes = [
  {
    path: '',
    title: 'Stations près de moi - Climora',
    loadComponent: () =>
      import('./front-office/stations-proches/stations-proches').then((m) => m.StationsProches),
  },
];

// pages d'administration, sous /admin/sources
export const ms2AdminRoutes: Routes = [
  {
    path: '',
    title: 'Sources et stations - Administration Climora',
    loadComponent: () => import('./back-office/sources/sources').then((m) => m.Sources),
  },
  {
    path: 'nouvelle',
    title: 'Ajouter une source - Administration Climora',
    loadComponent: () => import('./back-office/source-form/source-form').then((m) => m.SourceForm),
  },
  {
    path: ':id/modifier',
    title: 'Modifier une source - Administration Climora',
    loadComponent: () => import('./back-office/source-form/source-form').then((m) => m.SourceForm),
  },
  {
    path: ':id/stations/nouvelle',
    title: 'Ajouter une station - Administration Climora',
    loadComponent: () =>
      import('./back-office/station-form/station-form').then((m) => m.StationForm),
  },
  {
    path: 'stations/:stationId/modifier',
    title: 'Modifier une station - Administration Climora',
    loadComponent: () =>
      import('./back-office/station-form/station-form').then((m) => m.StationForm),
  },
];
