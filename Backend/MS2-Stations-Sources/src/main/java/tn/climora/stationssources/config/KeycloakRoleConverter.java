package tn.climora.stationssources.config;

import org.springframework.core.convert.converter.Converter;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;

import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

// meme convertisseur que ms5 : les roles du jeton keycloak deviennent ROLE_ADMIN, ROLE_USER
public class KeycloakRoleConverter implements Converter<Jwt, Collection<GrantedAuthority>> {

    @Override
    public Collection<GrantedAuthority> convert(Jwt jwt) {
        Set<GrantedAuthority> autorites = new LinkedHashSet<>();

        Object realmAccess = jwt.getClaim("realm_access");
        if (realmAccess instanceof Map<?, ?> realm) {
            ajouterRoles(realm.get("roles"), autorites);
        }
        Object resourceAccess = jwt.getClaim("resource_access");
        if (resourceAccess instanceof Map<?, ?> clients) {
            for (Object client : clients.values()) {
                if (client instanceof Map<?, ?> infos) {
                    ajouterRoles(infos.get("roles"), autorites);
                }
            }
        }
        return autorites;
    }

    private void ajouterRoles(Object roles, Set<GrantedAuthority> autorites) {
        if (roles instanceof List<?> liste) {
            for (Object role : liste) {
                if (role != null) {
                    autorites.add(new SimpleGrantedAuthority("ROLE_" + role.toString().toUpperCase()));
                }
            }
        }
    }
}
