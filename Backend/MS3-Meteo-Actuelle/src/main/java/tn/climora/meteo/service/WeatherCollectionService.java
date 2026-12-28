
package tn.climora.meteo.service;

import org.springframework.stereotype.Service;

import tn.climora.meteo.dto.OpenMeteoResponse;
import tn.climora.meteo.dto.VilleDTO;
import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.entity.MesureMeteo;
import tn.climora.meteo.enums.ConditionMeteo;
import tn.climora.meteo.enums.StatutCollecte;
import tn.climora.meteo.repository.CollecteRepository;
import tn.climora.meteo.repository.MesureMeteoRepository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class WeatherCollectionService {

    private final WeatherEventPublisher weatherEventPublisher;
    private final CollecteRepository collecteRepository;
    private final MesureMeteoRepository mesureRepository;
    private final OpenMeteoService openMeteoService;

    public WeatherCollectionService(
            WeatherEventPublisher weatherEventPublisher,
            CollecteRepository collecteRepository,
            MesureMeteoRepository mesureRepository,
            OpenMeteoService openMeteoService) {

        this.weatherEventPublisher = weatherEventPublisher;
        this.collecteRepository = collecteRepository;
        this.mesureRepository = mesureRepository;
        this.openMeteoService = openMeteoService;
    }

    public Collecte collectWeather(VilleDTO ville) {

        if (ville.getLatitude() == null || ville.getLongitude() == null) {
            throw new IllegalArgumentException(
                    "City coordinates are required");
        }

        Collecte collecte = new Collecte();
        collecte.setVilleId(String.valueOf(ville.getId()));
        collecte.setNomVille(ville.getName());
        collecte.setDateCollecte(LocalDateTime.now());
        collecte.setStatut(StatutCollecte.EN_COURS);
        collecte.setMesuresIds(new ArrayList<>());

        collecte = collecteRepository.save(collecte);

        try {
            OpenMeteoResponse response =
                    openMeteoService.getCurrentWeather(
                            ville.getLatitude(),
                            ville.getLongitude());

            OpenMeteoResponse.Current current = response.getCurrent();

            MesureMeteo mesure = new MesureMeteo();
            mesure.setCollecteId(collecte.getId());
            mesure.setVilleId(String.valueOf(ville.getId()));
            mesure.setNomVille(ville.getName());
            mesure.setTemperature(current.getTemperature());
            mesure.setHumidite(current.getHumidity());
            mesure.setVitesseVent(current.getWindSpeed());
            mesure.setPression(current.getPressure());

            ConditionMeteo condition =
                    WeatherCodeMapper.toCondition(current.getWeatherCode());

            mesure.setCondition(condition);
            mesure.setDateMesure(LocalDateTime.now());

            mesure = mesureRepository.save(mesure);

            collecte.setMesuresIds(List.of(mesure.getId()));
            collecte.setStatut(StatutCollecte.TERMINEE);

            Collecte savedCollecte = collecteRepository.save(collecte);

            // Publish weather notification to MS4 through RabbitMQ
            try {
                weatherEventPublisher.publishWeatherUpdate(mesure);
            } catch (Exception exception) {
                System.err.println(
                        "Weather saved, but RabbitMQ notification failed: "
                                + exception.getMessage());
            }

            return savedCollecte;

        } catch (Exception exception) {

            collecte.setStatut(StatutCollecte.ECHEC);
            collecteRepository.save(collecte);

            throw new IllegalStateException(
                    "Weather collection failed for city: "
                            + ville.getName(),
                    exception);
        }
    }
}
