# MS2 · Stations & sources

Microservice de Climora qui gère les sources de données météo (les API externes) et leurs stations de mesure.

- Nom dans Eureka : `MS2-Stations-Sources`
- Port : 8082
- Base de données : H2 en mode fichier (`./data/sources_db`), console sur `/h2-console`
- Documentation de l'API : Swagger sur `/swagger-ui.html`
- Versions : Spring Boot 4.1.2, Spring Cloud 2025.1.3, Java 17

## Lancer

Démarrer dans cet ordre : Eureka (8761), RabbitMQ (5672), MS1 · Localisation (8081), puis MS2 (`./mvnw spring-boot:run` dans ce dossier, ou depuis l'IDE).

## Communication synchrone avec OpenFeign : stations proches d'une ville

MS2 demande à MS1 les coordonnées d'une ville, puis renvoie les stations en service de la source d'observation active, de la plus proche à la plus éloignée.

`GET /api/stations/proches/ville/{villeId}?rayon=100` (rayon en km, 100 par défaut)

Déroulement d'un appel :
1. `StationServiceImpl` appelle `VilleClient.findById(villeId)`.
2. Feign construit la requête avec le nom du service : `GET http://ms1-localisation/api/villes/{id}`. Aucune URL ni aucun port n'est écrit dans le code.
3. Spring Cloud LoadBalancer remplace ce nom par l'adresse d'une instance UP, prise dans la copie locale du registre Eureka.
4. Le JSON de MS1 est converti en `VilleDto`, puis MS2 calcule les distances (formule de Haversine).

Classes : `feignClient/VilleClient`, `web/dto/VilleDto`, `web/dto/StationsVilleResponse`, et `@EnableFeignClients` sur `Ms2StationsSourcesApplication`.

### Gestion des erreurs

| Situation | Exception | Réponse de MS2 |
|---|---|---|
| Ville inexistante dans MS1 | `FeignException.NotFound` | 404 |
| MS1 arrêté ou absent d'Eureka | `RetryableException` / `FeignException` | 503 |
| Réponse de MS1 illisible pour `VilleDto` | `DecodeException` | 502 |
| Rayon négatif ou nul (MS1 n'est pas appelé) | `IllegalArgumentException` | 400 |

### Tests réalisés

| Test | Résultat |
|---|---|
| `GET /api/stations/proches/ville/1` (Sousse) | 200 : la ville venue de MS1 et ses stations proches, triées par distance |
| `GET /api/stations/proches/ville/999` | 404 |
| `GET /api/stations/proches/ville/1?rayon=0` | 400, sans appel à MS1 |
| MS1 arrêté, appel immédiat | 503, « Connection refused » |
| MS1 arrêté, appel deux minutes après | 503, « Load balancer does not contain an instance » |
| MS1 redémarré | 200, sans redémarrer MS2 |
| Console de MS2 | `---> GET http://ms1-localisation/api/villes/1` puis `<--- HTTP/1.1 200` |

## Communication asynchrone avec RabbitMQ

Quand une station passe à un statut autre que `EN_SERVICE` (`PATCH /api/stations/{id}/statut`), MS2 envoie un message dans la file `stationUnavailableQueue`, que MS4 · Alertes & notifications consomme.