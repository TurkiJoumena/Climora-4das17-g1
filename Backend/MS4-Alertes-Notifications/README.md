# MS4 · Alertes et notifications

Microservice Spring Boot (port 8084, base MongoDB `climora_alertes`) du projet Climora.
Il gère les règles d'alerte des utilisateurs, les alertes déclenchées, les notifications
(application et e-mail) et les préférences de notification.

## Relations avec les autres microservices

| Lien | Mode | Rôle |
|---|---|---|
| MS4 → MS1 Localisation | Synchrone, OpenFeign + Eureka | Vérifier que la ville existe avant de créer une règle d'alerte |
| MS6 Planificateur → MS4 | Asynchrone, RabbitMQ (`alerteQueue`) | Réception d'un événement d'activité risquée : création d'une alerte et d'une notification |
| MS4 → serveur SMTP | Synchrone | Envoi d'un e-mail si l'utilisateur l'a activé dans ses préférences |
| Front → MS4 | Synchrone, REST via la Gateway (`/api/ms4/**`) | Règles, notifications, préférences |

## Règles métier de `POST /api/ms4/regles`

| Cas | Code |
|---|---|
| Règle créée | 201 |
| `userId`, `villeId`, `typeMesure` ou `seuil` manquant, ou seuil incohérent (température hors de -60 à 60, vent hors de 0 à 300) | 400 |
| Ville inconnue dans MS1 | 404 |
| Règle déjà existante (même utilisateur, ville et mesure) | 409 |
| MS1 arrêté ou absent d'Eureka | 503 |
| Réponse de MS1 illisible | 502 |

## Flux asynchrone (MS6 → MS4)

1. MS6 publie un texte dans la file `alerteQueue` (format `userId|texte`).
2. Le consumer de MS4 crée une `AlerteDeclenchee` (origine `ACTIVITE`) puis une
   `Notification` `APPLICATION` en statut `ENVOYEE`.
3. Si l'utilisateur a une préférence avec `emailActif = true`, MS4 envoie un e-mail et
   enregistre une seconde notification `EMAIL` (`ENVOYEE` ou `ECHEC`).
   En cas d'échec d'envoi, la notification de l'application est conservée.

## Lancer

1. Démarrer RabbitMQ, MongoDB et Eureka, puis MS1, puis MS4.
2. Créer `secrets.properties` à la racine du module (ignoré par Git, ne jamais le commiter) :
   ```
   spring.mail.username=adresse@gmail.com
   spring.mail.password=mot_de_passe_d_application
   ```
3. Swagger : http://localhost:8084/swagger-ui.html

## Tests

- Message asynchrone : interface RabbitMQ → `alerteQueue` → Publish message, avec le
  payload `userId|texte`.
- Arrêter MS4, publier un message (il reste en `Ready`), redémarrer MS4 : il est traité.
- E-mail : créer une préférence (`emailActif: true`), puis publier un message pour cet utilisateur.
- MS1 arrêté : `POST /api/ms4/regles` renvoie 503.