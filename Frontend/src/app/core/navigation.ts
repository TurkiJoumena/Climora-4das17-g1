export interface LienMenu {
  libelle: string;
  chemin: string;
}

// menu du haut, partie utilisateurs (front office)
export const MENU_PRINCIPAL: LienMenu[] = [
  { libelle: 'Accueil', chemin: '/' },
  { libelle: 'Prévisions', chemin: '/previsions' },
  { libelle: 'Mes villes', chemin: '/villes' },
  { libelle: 'Activités', chemin: '/activites' },
  { libelle: 'Signalements', chemin: '/signalements' },
  { libelle: 'Mes alertes', chemin: '/notifications/regles' },
];

// onglets de l'administration (back office), un par microservice
export const MENU_ADMIN: LienMenu[] = [
  { libelle: 'Villes', chemin: '/admin/villes' },
  { libelle: 'Sources et stations', chemin: '/admin/sources' },
  { libelle: 'Collectes', chemin: '/admin/collectes' },
  { libelle: 'Prévisions', chemin: '/admin/previsions' },
  { libelle: "Types d'activités", chemin: '/admin/types-activites' },
  { libelle: 'Signalements', chemin: '/admin/signalements' },
];
