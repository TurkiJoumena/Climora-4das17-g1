# Climora, front (Angular)

Une seule application Angular pour tout Climora. Elle passe uniquement par la Gateway (port 8080), jamais directement par les ports des microservices.

Maquettes validées par l'équipe (piste C, Médina) : https://claude.ai/artifact/PFNaNEgKiZGg6JMzus6UES

## Prérequis

- Node.js 22.22.3 ou plus récent (ou 24.15 et plus). Vérifier avec `node -v`.
- npm, installé avec Node.

## Lancer le front

```bash
cd Frontend
npm install        # la première fois seulement
npm start          # puis ouvrir http://localhost:4200
```

Toutes les adresses `/api/...` sont envoyées à la Gateway `http://localhost:8080` (fichier `proxy.conf.json`). Démarrer avant : Eureka, la Gateway, puis votre microservice.

## Qui travaille où

| MS | Responsable | Dossier (`src/app/features/`) | Front office (utilisateurs) | Back office (administration) |
|---|---|---|---|---|
| MS1 | Mariem | `ms1-localisation` | `/villes`, bloc « Mes villes » de l'accueil | `/admin/villes` |
| MS2 | Ala | `ms2-stations-sources` | `/stations`, bloc « station » de l'accueil | `/admin/sources` |
| MS3 | Yosr | `ms3-meteo-actuelle` | `/meteo`, arche de l'accueil | `/admin/collectes` |
| MS4 | Malek | `ms4-alertes-notifications` | `/notifications`, bloc « Alerte en cours » | `/admin/regles` |
| MS5 | Hanin | `ms5-previsions` | `/previsions`, blocs « Aujourd'hui » et « Cette semaine » | `/admin/previsions` |
| MS6 | Joumena | `ms6-planificateur-activites` | `/activites`, bloc « Meilleur moment » | `/admin/types-activites` |
| MS7 | Équipe | `ms7-signalements` | `/signalements`, bloc « Signalements » | `/admin/signalements` |

Chaque page et chaque bloc de l'accueil contient un encadré « À faire » : remplacez-le par votre contenu. Rien n'est branché sur les microservices, chacun écrit sa propre logique.

## Organisation des dossiers

```
src/
├── styles/                couleurs, polices, boutons, badges, tableaux, formulaires
└── app/
    ├── core/              partie commune : en-tête, onglets d'administration, pied de page,
    │                      erreurs de l'API, messages après une action
    ├── shared/ui/         composants communs : icône, en-tête de page, alerte d'erreur, bloc à faire
    ├── pages/             accueil, guide des composants, page introuvable
    └── features/          un dossier par microservice
        └── ms2-stations-sources/
            ├── front-office/    pages et blocs pour les utilisateurs
            ├── back-office/     pages de l'administration
            └── ms2.routes.ts    les routes de vos pages
```

Pour importer un élément commun : `@core/...` et `@shared/...`, par exemple `import { AFaire } from '@shared/ui/a-faire/a-faire';`.

## Règles de l'équipe

- Chacun ne modifie que son dossier `features/msX-...`. Vos services et vos modèles vont aussi dans ce dossier.
- `core/`, `shared/`, `styles/`, `app.routes.ts` et `core/navigation.ts` sont communs : on les change par une pull request, en prévenant l'équipe.
- Une branche par personne, comme pour le backend.
- Pas de couleur écrite en dur : utiliser les variables (`var(--c-primaire)`) et les classes communes. Tout est montré avec le code à copier sur la page **Guide des composants** : http://localhost:4200/guide

## Ajouter une page

Exemple pour MS2 : une page « Ajouter une source » dans l'administration.

1. Générer le composant dans votre dossier :
   ```bash
   npx ng generate component features/ms2-stations-sources/back-office/source-form
   ```
2. Déclarer la route dans `ms2.routes.ts`, dans `ms2AdminRoutes` :
   ```ts
   {
     path: 'nouvelle',
     title: 'Ajouter une source - Administration Climora',
     loadComponent: () => import('./back-office/source-form/source-form').then((m) => m.SourceForm),
   },
   ```
3. La page s'ouvre à l'adresse `/admin/sources/nouvelle`. Lien vers elle : `<a routerLink="/admin/sources/nouvelle">`.

## Appeler votre microservice

Créer le service dans votre dossier, avec une adresse relative qui commence par `/api` :

```ts
@Injectable({ providedIn: 'root' })
export class SourceService {
  private readonly http = inject(HttpClient);

  lister() {
    return this.http.get<Source[]>('/api/sources');
  }
}
```

En cas d'erreur, la page reçoit toujours un objet `ApiErreur` `{ statut, message, horodatage }`, même si la Gateway ou le microservice ne répond pas. Pour l'afficher : `<app-alerte-erreur [erreur]="erreur" />`. L'exemple complet est dans le guide.

Votre route doit aussi exister dans la Gateway (`spring.cloud.gateway.server.webflux.routes`), sinon la Gateway répond 404.

## Pour plus tard

- Séance 8 (Keycloak) : protéger `/admin` avec le rôle ADMIN (l'emplacement est indiqué dans `app.routes.ts`) et brancher le bouton « Mon compte ».
- Séance 9 (Docker) : `npm run build` produit le site dans `dist/climora-web/browser`, à servir avec nginx en renvoyant `/api` vers la Gateway.
