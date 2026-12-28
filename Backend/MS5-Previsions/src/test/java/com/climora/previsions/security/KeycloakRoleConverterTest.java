package com.climora.previsions.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class KeycloakRoleConverterTest {

    private final KeycloakRoleConverter converter = new KeycloakRoleConverter();

    private Jwt jwt(Map<String, Object> claims) {
        Jwt.Builder builder = Jwt.withTokenValue("token")
            .header("alg", "none")
            .issuedAt(Instant.now())
            .expiresAt(Instant.now().plusSeconds(300))
            .subject("user-1");
        claims.forEach(builder::claim);
        return builder.build();
    }

    @Test
    void rolesDuRealmDeviennentDesAutorites() {
        Jwt jwt = jwt(Map.of("realm_access", Map.of("roles", List.of("admin", "user"))));

        Collection<GrantedAuthority> autorites = converter.convert(jwt);

        assertEquals(2, autorites.size());
        assertTrue(autorites.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
        assertTrue(autorites.stream().anyMatch(a -> a.getAuthority().equals("ROLE_USER")));
    }

    @Test
    void rolesDeClientSontLus() {
        Jwt jwt = jwt(Map.of("resource_access",
            Map.of("previsions-service", Map.of("roles", List.of("ADMIN")))));

        Collection<GrantedAuthority> autorites = converter.convert(jwt);

        assertEquals(1, autorites.size());
        assertTrue(autorites.stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void sansRoleAucuneAutorite() {
        assertTrue(converter.convert(jwt(Map.of("scope", "openid"))).isEmpty());
    }
}
