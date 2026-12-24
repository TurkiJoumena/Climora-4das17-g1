import { Routes } from '@angular/router';

import { adminGuard } from './core/auth/admin.guard';
import { authChildGuard, authGuard } from './core/auth/auth.guard';
import { AdminLayout } from './core/layout/admin-layout/admin-layout';
import { FrontLayout } from './core/layout/front-layout/front-layout';

// chaque microservice declare ses pages dans son fichier msX.routes.ts
export const routes: Routes = [
  {
    // back office : onglets d'administration, reserve au role ADMIN (keycloak)
    path: 'admin',
    component: AdminLayout,
    canActivate: [adminGuard],
    children: [
      { path: '', pathMatch: 'full', redirectTo: 'villes' },
      { path: 'villes', loadChildren: () => import('./features/ms1-localisation/ms1.routes').then((m) => m.ms1AdminRoutes) },
      { path: 'sources', loadChildren: () => import('./features/ms2-stations-sources/ms2.routes').then((m) => m.ms2AdminRoutes) },
      { path: 'collectes', loadChildren: () => import('./features/ms3-meteo-actuelle/ms3.routes').then((m) => m.ms3AdminRoutes) },
      { path: 'regles', loadChildren: () => import('./features/ms4-alertes-notifications/ms4.routes').then((m) => m.ms4AdminRoutes) },
      { path: 'previsions', loadChildren: () => import('./features/ms5-previsions/ms5.routes').then((m) => m.ms5AdminRoutes) },
      { path: 'types-activites', loadChildren: () => import('./features/ms6-planificateur-activites/ms6.routes').then((m) => m.ms6AdminRoutes) },
      { path: 'signalements', loadChildren: () => import('./features/ms7-signalements/ms7.routes').then((m) => m.ms7AdminRoutes) },
    ],
  },
  {
    // front office : pages des utilisateurs
    path: '',
    component: FrontLayout,
    children: [
      { path: '', title: 'Climora', loadComponent: () => import('./pages/accueil/accueil').then((m) => m.Accueil) },
      { path: 'villes', loadChildren: () => import('./features/ms1-localisation/ms1.routes').then((m) => m.ms1FrontRoutes) },
      { path: 'stations', loadChildren: () => import('./features/ms2-stations-sources/ms2.routes').then((m) => m.ms2FrontRoutes) },
      { path: 'meteo', loadChildren: () => import('./features/ms3-meteo-actuelle/ms3.routes').then((m) => m.ms3FrontRoutes) },
      { path: 'notifications', loadChildren: () => import('./features/ms4-alertes-notifications/ms4.routes').then((m) => m.ms4FrontRoutes) },
      { path: 'previsions', loadChildren: () => import('./features/ms5-previsions/ms5.routes').then((m) => m.ms5FrontRoutes) },
      {
        path: 'activites',
        canActivate: [authGuard],
        canActivateChild: [authChildGuard],
        loadChildren: () => import('./features/ms6-planificateur-activites/ms6.routes').then((m) => m.ms6FrontRoutes),
      },
      { path: 'signalements', loadChildren: () => import('./features/ms7-signalements/ms7.routes').then((m) => m.ms7FrontRoutes) },
      { path: 'guide', title: 'Guide des composants - Climora', loadComponent: () => import('./pages/guide/guide').then((m) => m.Guide) },
      { path: '**', title: 'Page introuvable - Climora', loadComponent: () => import('./pages/page-introuvable/page-introuvable').then((m) => m.PageIntrouvable) },
    ],
  },
];
