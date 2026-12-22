package tn.esprit.gateway;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        http
            .csrf(ServerHttpSecurity.CsrfSpec::disable)
            .authorizeExchange(ex -> ex
                .pathMatchers(HttpMethod.OPTIONS).permitAll()
                // actuator et swagger commun restent publics
                .pathMatchers("/actuator/**", "/swagger-ui.html", "/swagger-ui/**", "/webjars/**",
                    "/v3/api-docs/**", "/*/v3/api-docs").permitAll()
                // visiteur : consultation libre, sauf les donnees personnelles (favoris, notifications, activites...)
                .pathMatchers(HttpMethod.GET, "/api/villes/**", "/api/sources/**", "/api/stations/**",
                    "/api/meteo/**", "/api/mesures/**", "/api/previsions/**",
                    "/api/types-activites/**", "/api/signalements/**").permitAll()
                // le reste demande un jeton valide, le service verifie ensuite le role
                .anyExchange().authenticated()
            )
            .oauth2ResourceServer(o -> o.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
