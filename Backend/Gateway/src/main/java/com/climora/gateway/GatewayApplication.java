package com.climora.gateway;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.cloud.loadbalancer.annotation.LoadBalancerClient;
import org.springframework.context.annotation.Bean;

@LoadBalancerClient(name = "ms4-alertes-notifications", configuration = AlerteNotificationLoadBalancerConfig.class)
@EnableDiscoveryClient
@SpringBootApplication
public class GatewayApplication {

    public static void main(String[] args) {
        SpringApplication.run(GatewayApplication.class, args);
    }

    @Bean
    public RouteLocator gatewayRoutes(RouteLocatorBuilder builder) {
        return builder.routes()
                .route("ALERTES-NOTIFICATIONS", r -> r.path("/api/ms4/**")
                        .uri("lb://ms4-alertes-notifications"))
                .route("ALERTESNOTIFICATIONS-DOCS", r -> r.path("/ms4/v3/api-docs")
                        .filters(f -> f.rewritePath("/ms4/v3/api-docs", "/v3/api-docs"))
                        .uri("lb://ms4-alertes-notifications"))
                .build();
    }
}