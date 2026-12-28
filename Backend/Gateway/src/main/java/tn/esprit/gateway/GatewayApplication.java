package tn.esprit.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;

@LoadBalancerClient(name = "previsions-service", configuration = PrevisionsLoadBalancerConfig.class)
@EnableDiscoveryClient
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    // une route par service, retrouve dans eureka par son spring.application.name (majuscules ignorees)
    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("LOCALISATION", r -> r.path("/api/villes/**", "/api/favoris/**")
                .uri("lb://ms1-localisation"))
            .route("STATIONS-SOURCES", r -> r.path("/api/sources/**", "/api/stations/**")
                .uri("lb://ms2-stations-sources"))
            .route("METEO-ACTUELLE", r -> r.path("/api/meteo/**", "/api/mesures/**", "/api/collectes/**")
                .uri("lb://ms3-meteo-actuelle"))
            .route("ALERTES-NOTIFICATIONS", r -> r.path("/api/alertes/**", "/api/regles/**",
                    "/api/notifications/**", "/api/preferences/**")
                .uri("lb://ms4-alertes-notifications"))
            .route("PREVISIONS", r -> r.path("/api/previsions/**")
                .uri("lb://previsions-service"))
            .route("PLANIFICATEUR", r -> r.path("/api/activites/**", "/api/types-activites/**", "/api/evaluations/**")
                .uri("lb://planificateur"))
            .route("SIGNALEMENTS", r -> r.path("/api/signalements/**")
                .uri("lb://ms7-signalements"))
            // documentation de chaque service pour le swagger commun : /xxx/v3/api-docs devient /v3/api-docs
            .route("LOCALISATION-DOCS", r -> r.path("/localisation/v3/api-docs")
                .filters(f -> f.rewritePath("/localisation/v3/api-docs", "/v3/api-docs"))
                .uri("lb://ms1-localisation"))
            .route("STATIONS-SOURCES-DOCS", r -> r.path("/stations-sources/v3/api-docs")
                .filters(f -> f.rewritePath("/stations-sources/v3/api-docs", "/v3/api-docs"))
                .uri("lb://ms2-stations-sources"))
            .route("METEO-ACTUELLE-DOCS", r -> r.path("/meteo-actuelle/v3/api-docs")
                .filters(f -> f.rewritePath("/meteo-actuelle/v3/api-docs", "/v3/api-docs"))
                .uri("lb://ms3-meteo-actuelle"))
            .route("ALERTES-NOTIFICATIONS-DOCS", r -> r.path("/alertes-notifications/v3/api-docs")
                .filters(f -> f.rewritePath("/alertes-notifications/v3/api-docs", "/v3/api-docs"))
                .uri("lb://ms4-alertes-notifications"))
            .route("PREVISIONS-DOCS", r -> r.path("/previsions/v3/api-docs")
                .filters(f -> f.rewritePath("/previsions/v3/api-docs", "/v3/api-docs"))
                .uri("lb://previsions-service"))
            .route("PLANIFICATEUR-DOCS", r -> r.path("/planificateur/v3/api-docs")
                .filters(f -> f.rewritePath("/planificateur/v3/api-docs", "/v3/api-docs"))
                .uri("lb://planificateur"))
            // ms7 est en c# : swashbuckle publie sa documentation sur /swagger/v1/swagger.json
            .route("SIGNALEMENTS-DOCS", r -> r.path("/signalements/v3/api-docs")
                .filters(f -> f.rewritePath("/signalements/v3/api-docs", "/swagger/v1/swagger.json"))
                .uri("lb://ms7-signalements"))
            .build();
    }
}
