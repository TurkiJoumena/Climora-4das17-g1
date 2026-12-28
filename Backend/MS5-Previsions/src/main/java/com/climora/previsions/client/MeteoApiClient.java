package com.climora.previsions.client;

import com.climora.previsions.client.dto.SourceDto;
import com.climora.previsions.client.dto.VilleDto;
import com.climora.previsions.domain.entity.PrevisionJour;
import com.climora.previsions.domain.enums.ConditionPrevue;
import com.climora.previsions.exception.ExternalApiException;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Component
public class MeteoApiClient {

    private static final int NB_JOURS = 7;
    private final RestClient restClient;

    public MeteoApiClient() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(10000);
        this.restClient = RestClient.builder().requestFactory(factory).build();
    }

    public List<PrevisionJour> recupererPrevisions(SourceDto source, VilleDto ville) {
        if (source.urlApi() == null || source.urlApi().isBlank()) {
            throw new ExternalApiException("La source " + source.id() + " n'a pas d'URL d'API");
        }
        if (ville.latitude() == null || ville.longitude() == null) {
            throw new ExternalApiException("La ville " + ville.id() + " n'a pas de coordonnées");
        }
        try {
            OpenMeteoResponse reponse = restClient.get()
                .uri(source.urlApi()
                        + "?latitude={lat}&longitude={lon}"
                        + "&daily=temperature_2m_max,temperature_2m_min,precipitation_probability_max,weather_code"
                        + "&forecast_days=" + NB_JOURS + "&timezone=auto",
                    ville.latitude(), ville.longitude())
                .retrieve()
                .body(OpenMeteoResponse.class);
            return convertir(reponse);
        } catch (ExternalApiException e) {
            throw e;
        } catch (RuntimeException e) {
            throw new ExternalApiException("API météo '" + source.nom() + "' injoignable ou réponse illisible", e);
        }
    }

    private List<PrevisionJour> convertir(OpenMeteoResponse reponse) {
        if (reponse == null || reponse.daily() == null || reponse.daily().time() == null) {
            throw new ExternalApiException("Réponse de l'API météo vide ou inattendue");
        }
        Daily d = reponse.daily();
        List<PrevisionJour> jours = new ArrayList<>();
        for (int i = 0; i < d.time().size() && i < NB_JOURS; i++) {
            jours.add(new PrevisionJour(
                LocalDate.parse(d.time().get(i)),
                valeur(d.temperature_2m_min(), i),
                valeur(d.temperature_2m_max(), i),
                entier(d.precipitation_probability_max(), i),
                versCondition(entier(d.weather_code(), i))));
        }
        if (jours.isEmpty()) {
            throw new ExternalApiException("L'API météo n'a renvoyé aucun jour de prévision");
        }
        return jours;
    }

    static ConditionPrevue versCondition(Integer code) {
        if (code == null) return ConditionPrevue.NUAGEUX;
        if (code <= 1) return ConditionPrevue.ENSOLEILLE;
        if (code >= 95) return ConditionPrevue.ORAGE;
        boolean pluie = (code >= 51 && code <= 67) || (code >= 71 && code <= 86);
        return pluie ? ConditionPrevue.PLUIE : ConditionPrevue.NUAGEUX;
    }

    private static Double valeur(List<Double> l, int i) { return l != null && i < l.size() ? l.get(i) : null; }
    private static Integer entier(List<Integer> l, int i) { return l != null && i < l.size() ? l.get(i) : null; }

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record OpenMeteoResponse(Daily daily) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Daily(List<String> time, List<Double> temperature_2m_max,
                        List<Double> temperature_2m_min,
                        List<Integer> precipitation_probability_max,
                        List<Integer> weather_code) {}
}
