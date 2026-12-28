# Climora

Plateforme météo en microservices : villes, stations et sources de données, météo actuelle, prévisions sur 7 jours, alertes et notifications, planification d'activités selon la météo, signalements des utilisateurs.

Projet du module Applications Web Distribuées (ESPRIT, 2026-2027), classe 4DAS17, groupe 1, équipe Butterflies.

## Microservices

| Microservice | Rôle | Responsable | Port | Base |
|---|---|---|---|---|
| MS1 Localisation | villes et villes suivies | Mariem Aissa | 8081 | H2 |
| MS2 Stations & sources | stations météo, sources de données et leur supervision | Ala Dhouib | 8082 | H2 |
| MS3 Météo actuelle | mesures et collectes de la météo du moment | Yosr Saad | 8083 | MongoDB |
| MS4 Alertes & notifications | règles d'alerte, notifications sur le site et par e-mail | Malek Dabbek | 8084 | MongoDB |
| MS5 Prévisions | prévisions sur 7 jours | Hanin Lamouchi | 8085 | PostgreSQL |
| MS6 Planificateur d'activités | activités planifiées, évaluées selon la météo prévue | Joumena Turki | 8086 | PostgreSQL |
| MS7 Signalements | signalements, votes et modération (C# .NET) | service commun, réalisé par Hanin Lamouchi | 8087 | MySQL |

Autour d'eux : Eureka (8761), la Gateway (8080), le Config Server (8888), Keycloak (8180, realm `climora`, rôles `ADMIN` et `USER`), RabbitMQ (5672, interface sur 15672) et le front Angular (4200).

## Comment ça marche

- Le front n'appelle que la Gateway (`/api/...`) et la page de connexion de Keycloak.
- La Gateway contrôle le jeton, puis envoie chaque requête au bon service, qu'elle trouve dans Eureka. Chaque service vérifie ensuite le rôle.
- Au démarrage, chaque service lit sa configuration dans le Config Server (`Backend/config-server`) : un fichier commun à tous et un fichier à son nom. MS7, écrit en C#, le lit avec Steeltoe.
- Entre services : appels OpenFeign (par exemple MS6 demande à MS5 la prévision du jour de l'activité) et messages RabbitMQ : MS2 prévient MS1 de chaque nouvelle station (MS1 répond avec la ville la plus proche), MS3 et MS5 quand leur source active change, MS4 quand une station est hors service (MS4 prévient alors ceux qui ont une alerte sur la ville de cette station, que MS1 a donnée à sa création) ; MS4 transforme les mesures, les prévisions, les évaluations d'activités et les signalements validés en notifications, sur le site et par e-mail.
- Tout tourne avec Docker Compose, à partir des images Docker Hub de chacun.

## Lancer Climora

Prérequis : Docker (avec WSL sous Windows), Node.js pour le front, Python 3 pour les scripts.

1. À la racine : `cp .env.example .env` (WSL) ou `copy .env.example .env` (cmd). Gardez les mots de passe des bases tels quels. Si le port 8080 est déjà pris sur votre PC, mettez `GATEWAY_PORT=8093`.
2. `docker compose up -d`, puis attendez 1 à 2 minutes que les services apparaissent sur http://localhost:8761.
3. Comptes de test, une fois : `bash scripts/creer-comptes.sh admin:ADMIN,USER prenom1:USER prenom2:USER`. Le mot de passe est demandé au lancement et n'est enregistré nulle part.
4. Bouton « S'inscrire » du site, une fois : `bash scripts/activer-inscription.sh`.
5. Données de test, une fois : `python3 scripts/donnees-test.py admin prenom1 prenom2`.
6. Front : dans `Frontend`, `npm install`, puis `npx ng serve` (ajoutez `--proxy-config proxy.local.json`, un fichier à vous avec le bon port, si la Gateway n'est pas sur 8080). Le site est sur http://localhost:4200.

Vérifier les échanges entre services : `python3 scripts/verifier-flux.py admin prenom1` (8 vérifications : messages RabbitMQ, appels entre services, Config Server lu par les 7 services, sécurité). Ce que le Config Server envoie à un service : http://localhost:8888/MS2-Stations-Sources/default. Arrêter : `docker compose down` (les données restent).

Tous les détails (routes de la Gateway, Keycloak, Config Server, images, mise à jour d'un service) sont dans [`Backend/INFRA.md`](Backend/INFRA.md).

## Le dépôt

| Dossier | Contenu |
|---|---|
| `Backend/MS1-Localisation` à `Backend/MS7-Signalements` | le code de chaque microservice, repris de sa branche |
| `Backend/Gateway`, `Backend/eureka`, `Backend/config-server`, `Backend/keycloak` | Gateway, Eureka, Config Server et realm Keycloak communs |
| `Frontend` | le front Angular commun, avec les pages de chacun |
| `scripts` | comptes de test, inscription, données de test, vérification des échanges |
| `docker-compose.yml`, `.env.example` | tout Climora en conteneurs |
| `Documentation` | présentation du projet |

Branches : `main` réunit tout. `infra` (infrastructure commune) et `integration` (front commun) sont tenues par Ala. Chaque microservice garde aussi sa branche : `localisation`, `stations-sources`, `feature/ms3-meteo-actuelle`, `alertes-notifications`, `previsions`, `Planification` et `signalements`.
