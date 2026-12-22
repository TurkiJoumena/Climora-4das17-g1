package com.climora.previsions.controller;

import com.climora.previsions.exception.ResourceNotFoundException;
import com.climora.previsions.exception.ServiceUnavailableException;
import com.climora.previsions.service.IPrevisionService;
import com.climora.previsions.web.dto.PrevisionResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.time.LocalDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
class PrevisionSecurityTest {

    @Autowired
    private WebApplicationContext context;

    @MockitoBean
    private IPrevisionService service;

    @MockitoBean
    private JwtDecoder jwtDecoder;   // pas de vrai Keycloak dans les tests

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    }

    private static RequestPostProcessor admin() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_ADMIN"));
    }

    private static RequestPostProcessor user() {
        return jwt().authorities(new SimpleGrantedAuthority("ROLE_USER"));
    }

    @Test
    void consultationPubliqueSansJeton() throws Exception {
        when(service.getPrevisionsVille(1L))
            .thenReturn(new PrevisionResponse(1L, 1L, LocalDateTime.now(), List.of()));

        mockMvc.perform(get("/api/previsions/villes/1")).andExpect(status().isOk());
    }

    @Test
    void villeSansPrevisionDonne404() throws Exception {
        when(service.getPrevisionsVille(99L)).thenThrow(new ResourceNotFoundException("absente"));

        mockMvc.perform(get("/api/previsions/villes/99")).andExpect(status().isNotFound());
    }

    @Test
    void actualisationSansJetonDonne401() throws Exception {
        mockMvc.perform(post("/api/previsions/actualisations")).andExpect(status().isUnauthorized());
    }

    @Test
    void actualisationAvecRoleUserDonne403() throws Exception {
        mockMvc.perform(post("/api/previsions/actualisations").with(user()))
            .andExpect(status().isForbidden());
    }

    @Test
    void actualisationAvecRoleAdminDonne202() throws Exception {
        mockMvc.perform(post("/api/previsions/actualisations").with(admin()))
            .andExpect(status().isAccepted());

        verify(service).actualiser(null);
    }

    @Test
    void actualisationDUneVilleTransmetLeVilleId() throws Exception {
        mockMvc.perform(post("/api/previsions/actualisations").param("villeId", "5").with(admin()))
            .andExpect(status().isAccepted());

        verify(service).actualiser(5L);
    }

    @Test
    void microserviceDistantArreteDonne503() throws Exception {
        doThrow(new ServiceUnavailableException("MS2 arrêté")).when(service).actualiser(any());

        mockMvc.perform(post("/api/previsions/actualisations").with(admin()))
            .andExpect(status().isServiceUnavailable());
    }

    @Test
    void suppressionReserveeAAdmin() throws Exception {
        mockMvc.perform(delete("/api/previsions/3")).andExpect(status().isUnauthorized());
        mockMvc.perform(delete("/api/previsions/3").with(user())).andExpect(status().isForbidden());
        mockMvc.perform(delete("/api/previsions/3").with(admin())).andExpect(status().isNoContent());

        verify(service).supprimer(3L);
    }
}
