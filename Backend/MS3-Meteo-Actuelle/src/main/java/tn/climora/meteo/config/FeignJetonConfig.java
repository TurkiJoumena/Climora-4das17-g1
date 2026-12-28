package tn.climora.meteo.config;

import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpHeaders;
import org.springframework.web.context.request.RequestAttributes;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

// transmet le jeton de l'utilisateur aux services appeles par feign (ms1 le demande pour les villes suivies)
@Configuration
public class FeignJetonConfig {

    @Bean
    public RequestInterceptor relaisJeton() {
        return requete -> {
            RequestAttributes contexte = RequestContextHolder.getRequestAttributes();
            if (contexte instanceof ServletRequestAttributes) {
                String jeton = ((ServletRequestAttributes) contexte).getRequest().getHeader(HttpHeaders.AUTHORIZATION);
                if (jeton != null && !jeton.isBlank()) {
                    requete.header(HttpHeaders.AUTHORIZATION, jeton);
                }
            }
        };
    }
}
