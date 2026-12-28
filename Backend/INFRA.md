# Infrastructure commune de Climora (branche `infra`)

Cette branche réunit ce que tous les services partagent : Eureka, la Gateway, le realm Keycloak, la connexion dans le front et le docker-compose. Elle part de `main` et ne contient aucun microservice : chacun garde son code sur sa branche, et le docker-compose prend l'image Docker Hub de chacun.

| Dossier | Rôle | Port |
|---|---|---|
| `Backend/eureka` | Annuaire des services (celui de Hanin, inchangé) | 8761 |
| `Backend/Gateway` | Porte d'entrée unique : routes vers les 7 services, contrôle du jeton, Swagger commun | 8080 |
| `Backend/keycloak/climora-realm.json` | Realm `climora` à importer : rôles `ADMIN` et `USER`, client `climora-front` | 8180 |
| `Frontend/src/app/core/auth` | Connexion dans le front : page de Keycloak, garde de l'administration, jeton ajouté aux appels `/api` | 4200 |
| `docker-compose.yml` | Tout Climora en conteneurs, à partir des images Docker Hub de chacun | |
| `.env.example` | Modèle du fichier `.env` : mots de passe des bases, port de la Gateway | |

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
- Swagger commun : `http://localhost:8080/swagger-ui.html`, une entrée par service. Le service doit exposer `/v3/api-docs` sans jeton (MS7, en C# : `/swagger/v1/swagger.json`, réécrit par la route `SIGNALEMENTS-DOCS`).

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

## Docker Compose : tout Climora d'une commande

Le `docker-compose.yml` (à la racine de cette branche) lance tout Climora à partir des **images Docker Hub** de chacun. Rien n'est construit ici : pas besoin d'avoir le code des autres, ni de fusionner les branches.

| Service | Image | Responsable |
|---|---|---|
| Eureka, Gateway | `joumena/climora-eureka:v1`, `aladhouib/climora-gateway:1.0` | Joumena (code de cette branche ; Gateway reconstruite par Ala avec MS7 dans le Swagger commun) |
| Config Server | `aladhouib/climora-config-server:1.1` | Ala (`Backend/config-server`) |
| MS1 Localisation | `aladhouib/climora-ms1:1.1` | Mariem (image construite par Ala : config server) |
| MS2 Stations & sources | `aladhouib/ms2:1.4` | Ala |
| MS3 Météo actuelle | `aladhouib/climora-ms3-meteo-actuelle:1.1` | Yosr (image construite par Ala : jeton transmis à MS1, sécurité Keycloak) |
| MS4 Alertes & notifications | `aladhouib/climora-ms4-alertes:1.5` | Malek (image construite par Ala : files `stationUnavailableQueue` et `stationAddedQueue` de MS2 avec leurs notifications, nom de la ville dans les alertes et les e-mails) |
| MS5 Prévisions | `hanin328/climora-ms5-previsions:1.0` | Hanin |
| MS6 Planificateur d'activités | `aladhouib/climora-ms6-planification:1.0` | Joumena (image construite par Ala : config server) |
| MS7 Signalements | `aladhouib/climora-ms7-signalements:1.0` | Hanin (image construite par Ala : config server) |

Avec eux : RabbitMQ, Keycloak (le realm `climora-realm.json` est importé au démarrage), 2 MongoDB, 2 PostgreSQL et 1 MySQL, chacun avec son volume. MS7 est en C# : ses réglages passent par des variables avec un double tiret bas (`Services__Ms1Url`, `Keycloak__MetadataAddress`...). Seuls la Gateway (8080), Keycloak (8180), Eureka (8761), le Config Server (8888) et RabbitMQ (5672, interface 15672) sont ouverts sur votre PC : les services et les bases ne sont joignables que par la Gateway.

Chaque service reçoit ses adresses par des variables d'environnement (Eureka, RabbitMQ, sa base, l'issuer et le `jwk-set-uri` de Keycloak) : elles remplacent celles de son `application.properties`, sans toucher au code ni à l'image. Les services Java tournent à l'heure de Tunis (`TZ: Africa/Tunis` dans `x-java-env`) : sans elle, les conteneurs sont en UTC et les heures affichées ont une heure de retard. MS7 enregistre ses dates en UTC : le front les convertit à l'heure locale.

### Config Server

- `Backend/config-server` (port 8888, enregistré dans Eureka) : mode `native`, un fichier par service dans `src/main/resources/config-repo`, nommé comme son `spring.application.name` (`ms1-localisation.properties`, `MS2-Stations-Sources.properties`, `previsions-service.properties`, `planificateur.properties`, `ms7-signalements.properties`...), plus `application.properties` commun à tous.
- Les 7 services le lisent au démarrage. MS1 à MS6 (Java) : dépendance `spring-cloud-starter-config` et `spring.config.import=optional:configserver:http://localhost:8888` dans leur `application.properties` ; dans le compose, la variable `SPRING_CONFIG_IMPORT` remplace `localhost` par `config-server`. MS7 (C#) : paquet `Steeltoe.Configuration.ConfigServer`, `builder.AddConfigServer()` dans `Program.cs`, nom `Spring:Application:Name` dans `appsettings.json` ; dans le compose, `Spring__Cloud__Config__Uri`. `optional:` (et `FailFast` à false par défaut chez Steeltoe) : sans Config Server, le service démarre quand même avec son propre fichier.
- Vérifier : http://localhost:8888/MS2-Stations-Sources/default (les propriétés envoyées à MS2), puis `docker compose logs ms2-stations-sources | grep -i "config"` (ligne « Fetching config from server » ; pour MS7 : ligne « Config server : ms7-signalements.properties »).
- Ajouter son service : la dépendance, la ligne `spring.config.import`, un fichier `<spring.application.name>.properties` dans `config-repo`, une nouvelle image du Config Server et de son service, puis `SPRING_CONFIG_IMPORT` et `depends_on: config-server` dans le compose.

### Lancer

1. Ouvrir la branche `infra` dans un dossier à part (voir « Utiliser la branche » plus haut), ou `git pull` si vous l'avez déjà.
2. À la racine : `copy .env.example .env` (cmd) ou `cp .env.example .env` (WSL). Le `.env` reste sur votre PC (il est dans `.gitignore`).
3. `docker compose up -d`, toujours à la racine. La première fois, Docker télécharge les images (quelques minutes).
4. Vérifier : `docker compose ps`, Eureka sur http://localhost:8761 (les services arrivent en 1 à 2 minutes), RabbitMQ sur http://localhost:15672 (guest / guest), Swagger commun sur http://localhost:8080/swagger-ui.html. Les logs d'un service : `docker compose logs -f ms2-stations-sources`.
5. Comptes de test, une seule fois, dans WSL à la racine : `bash scripts/creer-comptes.sh admin:ADMIN,USER prenom1:USER prenom2:USER` (un compte `nom:ROLES` par argument). Le script demande un mot de passe commun à ces comptes, sans l'enregistrer nulle part, et remplit e-mail, prénom et nom (sinon Keycloak refuse le jeton). L'administrateur a `ADMIN` **et** `USER` (MS4 demande `USER` partout). Les comptes restent d'un démarrage à l'autre. À la main aussi : console http://localhost:8180/admin (admin / admin) → realm `climora` → Users. Pour le bouton « S'inscrire » du front, une fois : `bash scripts/activer-inscription.sh` (inscription ouverte sur la page de Keycloak, pages en français, rôle `USER` donné à chaque nouveau compte).
6. Données de test, une seule fois : `python3 scripts/donnees-test.py admin prenom1 prenom2` (le compte admin d'abord). Il passe par la Gateway et crée des villes (MS1), les villes suivies de chacun, des règles d'alerte (MS4), une mesure par ville (MS3), les prévisions (MS5), des types d'activités et une activité par personne (MS6), des signalements avec des votes (MS7). Relancé, il ne crée pas de doublons ; le résumé à la fin dit quelle étape a échoué.
7. Arrêter : `docker compose down` (les données restent). Tout effacer, bases et comptes compris : `docker compose down -v`.

Port 8080 déjà pris sur votre PC (Oracle chez Ala) : mettez `GATEWAY_PORT=8093` dans `.env`, la Gateway sera sur http://localhost:8093.

### Mettre à jour son service

1. Reconstruire le jar (`mvnw.cmd clean package -DskipTests`), puis l'image avec un **nouveau tag**, et la pousser : `docker build -t moncompte/monservice:v2 .` puis `docker push moncompte/monservice:v2`.
2. Changer le tag de son service dans `docker-compose.yml`, sur cette branche (un petit commit, par exemple `infra: compose, ms4 en v2`).
3. Chez chacun : `git pull`, `docker compose pull`, `docker compose up -d`.

### Le front

Il n'est pas encore dans le docker-compose. Les pages de tout le monde sont réunies sur la branche `integration` (le front de chaque branche, fusionné et vérifié avec `ng build`). Dans son dossier `Frontend` : `npm install` la première fois, puis `npx ng serve --proxy-config proxy.local.json`, avec un `proxy.local.json` à vous (à ne pas commiter) qui envoie `/api` vers la Gateway (http://localhost:8080, ou 8093). Le site est sur http://localhost:4200.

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

- Le front dans le docker-compose : un Dockerfile pour le front de la branche `integration`, et nginx qui renvoie `/api` vers la Gateway.
- CORS : inutile tant que le front passe par le proxy d'Angular (plus tard, par nginx).
