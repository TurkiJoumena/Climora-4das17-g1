package com.climora.previsions.service;

import com.climora.previsions.client.LocalisationClient;
import com.climora.previsions.client.MeteoApiClient;
import com.climora.previsions.client.dto.SourceDto;
import com.climora.previsions.client.dto.VilleDto;
import com.climora.previsions.domain.entity.Prevision;
import com.climora.previsions.domain.entity.PrevisionJour;
import com.climora.previsions.domain.enums.ConditionPrevue;
import com.climora.previsions.exception.ServiceUnavailableException;
import com.climora.previsions.producer.ForecastProducer;
import com.climora.previsions.repository.PrevisionRepository;
import com.climora.previsions.service.impl.PrevisionServiceImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.transaction.PlatformTransactionManager;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PrevisionServiceImplTest {

    private PrevisionRepository repository;
    private ForecastProducer producer;
    private LocalisationClient localisationClient;
    private SourceActiveService sourceActiveService;
    private MeteoApiClient meteoApiClient;
    private PrevisionServiceImpl service;

    private final SourceDto source = new SourceDto(7L, "Open-Meteo",
        "https://api.open-meteo.com/v1/forecast", null, "PREVISION", "COORDONNEES", 1, "ACTIVE");

    @BeforeEach
    void setUp() {
        repository = mock(PrevisionRepository.class);
        producer = mock(ForecastProducer.class);
        localisationClient = mock(LocalisationClient.class);
        sourceActiveService = mock(SourceActiveService.class);
        meteoApiClient = mock(MeteoApiClient.class);
        service = new PrevisionServiceImpl(repository, producer, localisationClient,
            sourceActiveService, meteoApiClient, mock(PlatformTransactionManager.class));

        when(sourceActiveService.getSourceActive()).thenReturn(source);
        when(repository.save(any(Prevision.class))).thenAnswer(inv -> inv.getArgument(0));
    }

    private List<PrevisionJour> jours() {
        return List.of(
            new PrevisionJour(LocalDate.now(), 12.0, 20.0, 10, ConditionPrevue.ENSOLEILLE),
            new PrevisionJour(LocalDate.now().plusDays(1), 11.0, 18.0, 60, ConditionPrevue.PLUIE));
    }

    @Test
    void actualiserUneVilleCreeLaPrevisionEtPublieForecastUpdated() {
        when(localisationClient.getVille(1L)).thenReturn(new VilleDto(1L, "Tunis", 36.8, 10.18));
        when(meteoApiClient.recupererPrevisions(eq(source), any(VilleDto.class))).thenReturn(jours());
        when(repository.findByVilleId(1L)).thenReturn(Optional.empty());

        service.actualiser(1L);

        verify(repository).save(any(Prevision.class));
        verify(producer).envoyerForecastUpdated(eq(1L), any());
    }

    @Test
    void villeOuMs1EnPanneAucunEvenementPublie() {
        when(localisationClient.getVille(9L)).thenThrow(new ServiceUnavailableException("MS1 arrêté"));

        assertThrows(ServiceUnavailableException.class, () -> service.actualiser(9L));

        verify(repository, never()).save(any());
        verify(producer, never()).envoyerForecastUpdated(any(), any());
    }

    @Test
    void actualisationGlobaleUneVilleEnEchecNeBloquePasLesAutres() {
        when(repository.findAllVilleIds()).thenReturn(List.of(1L, 2L));
        when(localisationClient.getVille(1L)).thenThrow(new RuntimeException("boom"));
        when(localisationClient.getVille(2L)).thenReturn(new VilleDto(2L, "Sfax", 34.74, 10.76));
        when(meteoApiClient.recupererPrevisions(eq(source), any(VilleDto.class))).thenReturn(jours());
        when(repository.findByVilleId(2L)).thenReturn(Optional.empty());

        service.actualiser(null);

        verify(producer).envoyerForecastUpdated(eq(2L), any());
        verify(producer, never()).envoyerForecastUpdated(eq(1L), any());
    }
}
