package com.climora.previsions.service;

import com.climora.previsions.client.SourcesClient;
import com.climora.previsions.client.dto.SourceDto;
import com.climora.previsions.exception.ServiceUnavailableException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class SourceActiveServiceTest {

    private SourceDto source(long id) {
        return new SourceDto(id, "Open-Meteo", "https://api.open-meteo.com/v1/forecast",
            null, "PREVISION", "COORDONNEES", 1, "ACTIVE");
    }

    @Test
    void sourceGardeeEnMemoireApresLePremierAppel() {
        SourcesClient client = mock(SourcesClient.class);
        when(client.getSourceActive("PREVISION")).thenReturn(source(1L));
        SourceActiveService service = new SourceActiveService(client);

        assertEquals(1L, service.getSourceActive().id());
        assertEquals(1L, service.getSourceActive().id());

        verify(client, times(1)).getSourceActive("PREVISION");   // un seul appel Feign
    }

    @Test
    void rafraichirRemplaceLaSourceApresSourceActiveChanged() {
        SourcesClient client = mock(SourcesClient.class);
        when(client.getSourceActive("PREVISION")).thenReturn(source(1L), source(2L));
        SourceActiveService service = new SourceActiveService(client);

        service.getSourceActive();
        service.rafraichir();   // déclenché par l'événement RabbitMQ

        assertEquals(2L, service.getSourceActive().id());
    }

    @Test
    void ms2IndisponibleOnGardeLaDerniereSourceConnue() {
        SourcesClient client = mock(SourcesClient.class);
        when(client.getSourceActive("PREVISION"))
            .thenReturn(source(1L))
            .thenThrow(new IllegalStateException("MS2 arrêté"));
        SourceActiveService service = new SourceActiveService(client);

        service.getSourceActive();

        assertEquals(1L, service.rafraichir().id());
    }

    @Test
    void ms2IndisponibleSansSourceConnueDonne503() {
        SourcesClient client = mock(SourcesClient.class);
        when(client.getSourceActive("PREVISION")).thenThrow(new IllegalStateException("MS2 arrêté"));
        SourceActiveService service = new SourceActiveService(client);

        assertThrows(ServiceUnavailableException.class, service::getSourceActive);
    }
}
