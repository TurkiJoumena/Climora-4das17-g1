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

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
            .route("PREVISIONS", r -> r.path("/api/previsions/**")
                .uri("lb://previsions-service"))
            .route("PREVISIONS-DOCS", r -> r.path("/previsions/v3/api-docs")
                .filters(f -> f.rewritePath("/previsions/v3/api-docs", "/v3/api-docs"))
                .uri("lb://previsions-service"))
            .build();
    }
}
