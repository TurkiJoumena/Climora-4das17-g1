
package tn.climora.meteo.service;

import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

import tn.climora.meteo.dto.OpenMeteoResponse;
import tn.climora.meteo.dto.SourceDTO;

import java.net.URI;

@Service
public class OpenMeteoService {

    private final RestClient restClient;
    private final SourceStationService sourceStationService;

    public OpenMeteoService(
            RestClient.Builder restClientBuilder,
            SourceStationService sourceStationService) {

        this.restClient = restClientBuilder.build();
        this.sourceStationService = sourceStationService;
    }

    public OpenMeteoResponse getCurrentWeather(
            double latitude,
            double longitude) {

        // Get the active weather source from MS2
        SourceDTO source = sourceStationService.getActiveSource();

        // la source active peut marcher par station (metar) : on prend alors celle qui marche avec des coordonnees
        if (source == null || !"COORDONNEES".equalsIgnoreCase(source.getModeAcces())) {
            source = sourceStationService.getSourceParCoordonnees();
        }

        if (source == null || source.getUrlApi() == null
                || source.getUrlApi().isBlank()) {
            throw new IllegalStateException(
                    "No weather source with COORDONNEES access mode available in MS2");
        }

        // Build the request using the URL provided by MS2
        URI uri = UriComponentsBuilder
                .fromUriString(source.getUrlApi())
                .queryParam("latitude", latitude)
                .queryParam("longitude", longitude)
                .queryParam(
                        "current",
                        "temperature_2m,relative_humidity_2m,"
                                + "wind_speed_10m,surface_pressure,weather_code")
                .queryParam("timezone", "auto")
                .build()
                .encode()
                .toUri();

        // Call the external weather provider
        OpenMeteoResponse response = restClient
                .get()
                .uri(uri)
                .retrieve()
                .body(OpenMeteoResponse.class);

        if (response == null || response.getCurrent() == null) {
            throw new IllegalStateException(
                    "The weather provider returned an empty response");
        }

        return response;
    }
}
