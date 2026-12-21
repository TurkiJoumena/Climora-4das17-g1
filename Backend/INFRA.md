# Infrastructure commune de Climora (branche `infra`)

Cette branche réunit ce que tous les services partagent : Eureka, la Gateway, le realm Keycloak et la connexion dans le front. Elle part de `main` et ne contient aucun microservice : chacun garde son code sur sa branche.

| Dossier | Rôle | Port |
|---|---|---|
| `Backend/eureka` | Annuaire des services (celui de Hanin, inchangé) | 8761 |
| `Backend/Gateway` | Porte d'entrée unique : routes vers les 7 services, contrôle du jeton, Swagger commun | 8080 |
| `Backend/keycloak/climora-realm.json` | Realm `climora` à importer : rôles `ADMIN` et `USER`, client `climora-front` | 8180 |
| `Frontend/src/app/core/auth` | Connexion dans le front : page de Keycloak, garde de l'administration, jeton ajouté aux appels `/api` | 4200 |

## Décisions de l'équipe (sondages du 20 décembre)

1. Keycloak sur `http://localhost:8180`, realm `climora`. Issuer pour tous : `http://localhost:8180/realms/climora`.
2. Rôles du realm `ADMIN` et `USER`, les mêmes pour tous. Convertisseur commun : `KeycloakRoleConverter` (celui de MS5, repris dans MS2).
3. La Gateway contrôle le jeton, puis chaque service contrôle le rôle (la sécurité de l'atelier dans chaque service).
4. Visiteur sans connexion : il peut consulter (GET), sauf les données personnelles.
5. Les GET appelés par d'autres services en OpenFeign restent publics (`permitAll`) dans le service qui les expose.
6. Gateway et Eureka : celles de Hanin.
7. RabbitMQ : un conteneur local dans le docker-compose (plus de CloudAMQP).
8. Fichiers communs : cette branche, puis une PR vers `main`.

## Routes de la Gateway

| Service | Nom dans Eureka | Chemins | GET sans connexion |
|---|---|---|---|
| MS1 Localisation | `ms1-localisation` | `/api/villes/**`, `/api/favoris/**` | villes : oui, favoris : non |
| MS2 Stations & sources | `MS2-Stations-Sources` | `/api/sources/**`, `/api/stations/**` | oui |
| MS3 Météo actuelle | `MS3-Meteo-Actuelle` | `/api/meteo/**`, `/api/mesures/**`, `/api/collectes/**` | météo et mesures : oui, collectes : non |
| MS4 Alertes & notifications | `MS4-Alertes-Notifications` | `/api/alertes/**`, `/api/regles/**`, `/api/notifications/**`, `/api/preferences/**` | non |
| MS5 Prévisions | `previsions-service` | `/api/previsions/**` | oui |
| MS6 Planificateur | `planificateur` | `/api/activites/**`, `/api/types-activites/**`, `/api/evaluations/**` | types d'activités : oui, le reste : non |
| MS7 Signalements | `ms7-signalements` | `/api/signalements/**` | oui |

- Le nom dans Eureka est le `spring.application.name` du service. Eureka ne tient pas compte des majuscules.
- Tout ce qui n'est pas marqué « oui » demande un jeton valide du realm `climora`, sinon la Gateway répond 401. La Gateway transmet ensuite le jeton au service, qui vérifie le rôle (`hasRole("ADMIN")`, etc.).
- Les appels OpenFeign entre services ne passent pas par la Gateway : ils vont directement d'un service à l'autre grâce à Eureka. C'est pour ça que les GET utilisés par les autres restent publics dans chaque service.
- Swagger commun : `http://localhost:8080/swagger-ui.html`, une entrée par service. Le service doit exposer `/v3/api-docs` sans jeton.

## Connexion dans le front

- Le bouton « Se connecter » de l'en-tête envoie sur la page de connexion de Keycloak (Authorization Code + PKCE, client `climora-front`), puis revient sur Climora.
- Une fois connecté : le nom apparaît dans le menu du compte, avec « Se déconnecter ». Le jeton est ajouté tout seul à chaque appel `/api/...` : rien à faire dans vos services Angular.
- Le menu Administration et les pages `/admin/...` sont réservés au rôle `ADMIN`. Un visiteur est envoyé sur la page de connexion, un `USER` revient à l'accueil avec un message.
- Dans vos pages, `inject(Session)` (`core/auth/session.ts`) donne `connecte()`, `nom()` et `estAdmin()`, par exemple pour n'afficher un bouton qu'à l'administrateur.
- Fichiers : `core/auth/keycloak.ts` (configuration), `core/auth/session.ts`, `core/auth/admin.guard.ts`, l'en-tête (`core/layout/en-tete`) et `public/silent-check-sso.html`.
- Pour lancer : `npm ci` dans `Frontend` (nouvelles dépendances `keycloak-angular` et `keycloak-js`), puis `npx ng serve`.
- Si vous avez créé le client `climora-front` à la main : Clients → climora-front → Valid post logout redirect URIs : `http://localhost:4200/*`. Sinon la déconnexion reste bloquée sur une page de Keycloak.

## Utiliser la branche

### 1. Keycloak avec le realm commun

1. Lancer Keycloak sur le port 8180 (WSL ou terminal), si vous ne l'avez pas déjà :
   ```
   docker run -d --name keycloak-climora -p 8180:8180 -e KC_BOOTSTRAP_ADMIN_USERNAME=admin -e KC_BOOTSTRAP_ADMIN_PASSWORD=admin -v keycloak_climora_data:/opt/keycloak/data quay.io/keycloak/keycloak:26.3.1 start-dev --http-port=8180
   ```
2. Console `http://localhost:8180/admin` (admin / admin) → Manage realms → Create realm → Resource file : choisir `Backend/keycloak/climora-realm.json` → Create.
   Si vous avez déjà un realm `climora`, supprimez-le d'abord (Realm settings → Action → Delete) pour avoir exactement le même que tout le monde.
3. Créer deux utilisateurs de test. Le fichier n'en contient pas, pour ne mettre aucun mot de passe dans Git.
   Users → Create new user → nom d'utilisateur, email, prénom, nom, Email verified → Create → Credentials → Set password (Temporary : Off) → Role mapping → Assign role → rôles du realm → `ADMIN` pour l'un, `USER` pour l'autre.
4. Jeton dans Postman : Authorization → OAuth 2.0 → Configure New Token :
   - Grant type : Password Credentials
   - Access Token URL : `http://localhost:8180/realms/climora/protocol/openid-connect/token`
   - Client ID : `climora-front` (pas de secret)
   - Username et Password : votre utilisateur de test
   - Scope : `openid`
   - Client Authentication : Send client credentials in body

### 2. Lancer Eureka puis la Gateway

1. Avant la fusion dans `main`, récupérer la branche dans un deuxième dossier, sans quitter la vôtre :
   ```
   git fetch origin
   git worktree add ..\Climora-infra infra
   ```
2. IntelliJ : ouvrir `Backend/eureka` et lancer `EurekaApplication` (8761), puis ouvrir `Backend/Gateway` et lancer `GatewayApplication` (8080).
   Si le port 8080 est déjà pris sur votre PC, ajoutez `--server.port=8093` dans Program arguments de la configuration de lancement (ne le committez pas).
3. Lancer votre service : il doit apparaître sur `http://localhost:8761`.
4. Tester avec Postman, en passant par la Gateway (`http://localhost:8080/api/...`) :
   - un GET public sans jeton → votre service répond ;
   - une écriture sans jeton → 401, la Gateway bloque ;
   - la même écriture avec un jeton → la requête arrive à votre service, qui vérifie le rôle.

### 3. Après la fusion de `infra` dans `main`

Ceux qui ont leur propre Gateway ou Eureka dans leur branche (Hanin, Joumena, Malek) les suppriment d'abord, sinon Git signalera des conflits :

```
git rm -r Backend/Gateway Backend/eureka
git commit -m "on utilise la gateway et l'eureka communs (branche infra)"
git fetch origin
git merge origin/main
```

Malek : vos dossiers s'appellent `Backend/Gateway` et `Backend/Eureka`, donc `git rm -r Backend/Gateway Backend/Eureka`.

## Ce que chaque service doit aligner

- Tous : l'issuer `http://localhost:8180/realms/climora` et le `jwk-set-uri` `http://localhost:8180/realms/climora/protocol/openid-connect/certs`, le `KeycloakRoleConverter`, les GET utilisés par les autres en `permitAll`, `/v3/api-docs/**` public, et le nom du tableau.
- MS1 (Mariem) : ajouter la sécurité de l'atelier, avec `GET /api/villes/**` public (MS2 et MS5 l'appellent) et `/api/favoris/**` protégé.
- MS3 (Yosr) : ajouter la sécurité de l'atelier ; RabbitMQ local (`spring.rabbitmq.host=localhost`, guest / guest) à la place de CloudAMQP.
- MS4 (Malek) : chemins sans `/ms4` (`/api/alertes`, `/api/regles`, `/api/notifications`, `/api/preferences`) ; ajouter la sécurité de l'atelier.
- MS5 (Hanin) : rien à changer pour Keycloak.
- MS6 (Joumena) : realm `climora` en minuscules dans l'issuer, rôles du realm (convertisseur commun) au lieu de `planificateur-service`, chemins en `/api/...`, `GET /api/types-activites/**` public.
- MS7 : s'enregistrer dans Eureka sous le nom `ms7-signalements`, chemins `/api/signalements/**`.

Si votre nom ou vos chemins diffèrent du tableau, dites-le : on corrige la route.

## Ce qui manque encore

- `docker-compose.yml` : après l'atelier Docker Compose. Chacun fournit son Dockerfile, un jar qui se construit, et les infos de sa base (image, port, nom, utilisateur).
- Config Server : en attente de la réponse du prof.
- CORS : inutile tant que le front passe par le proxy d'Angular ; à revoir avec le docker-compose.
