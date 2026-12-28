package tn.climora.stationssources.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import tn.climora.stationssources.domain.SourceDonnees;
import tn.climora.stationssources.domain.Station;
import tn.climora.stationssources.domain.enums.ModeAcces;
import tn.climora.stationssources.domain.enums.StatutSource;
import tn.climora.stationssources.domain.enums.StatutStation;
import tn.climora.stationssources.domain.enums.TypeDonnees;
import tn.climora.stationssources.repository.ISourceDonneesRepository;
import tn.climora.stationssources.repository.IStationRepository;

// donnees de depart, ajoutees seulement si la base est vide (nouveau pc, conteneur docker)
@Component
@RequiredArgsConstructor
public class DonneesInitiales implements CommandLineRunner {

    private final ISourceDonneesRepository sourceRepository;
    private final IStationRepository stationRepository;

    @Override
    public void run(String... args) {
        if (sourceRepository.count() > 0) {
            return;
        }

        SourceDonnees metar = sourceRepository.save(source("AviationWeather METAR",
                "https://aviationweather.gov/api/data/metar",
                "https://aviationweather.gov/api/data/metar?ids=DTTA&format=json",
                TypeDonnees.OBSERVATION, ModeAcces.STATION, 1, StatutSource.ACTIVE));
        sourceRepository.save(source("Open-Meteo",
                "https://api.open-meteo.com/v1/forecast",
                "https://api.open-meteo.com/v1/forecast?latitude=36.85&longitude=10.23&daily=temperature_2m_max",
                TypeDonnees.PREVISION, ModeAcces.COORDONNEES, 1, StatutSource.ACTIVE));
        sourceRepository.save(source("Open-Meteo current",
                "https://api.open-meteo.com/v1/forecast",
                "https://api.open-meteo.com/v1/forecast?latitude=36.85&longitude=10.23&current=temperature_2m",
                TypeDonnees.OBSERVATION, ModeAcces.COORDONNEES, 2, StatutSource.DISPONIBLE));

        // aeroports tunisiens suivis par aviationweather (codes OACI)
        stationRepository.save(station("Tunis-Carthage", "DTTA", 36.851, 10.227, metar));
        stationRepository.save(station("Monastir", "DTMB", 35.758, 10.755, metar));
        stationRepository.save(station("Enfidha", "DTNH", 36.074, 10.436, metar));
        stationRepository.save(station("Sfax", "DTTX", 34.718, 10.691, metar));

        System.out.println("Donnees initiales ajoutees : 3 sources et 4 stations");
    }

    private SourceDonnees source(String nom, String urlApi, String urlTest, TypeDonnees type,
                                 ModeAcces mode, int priorite, StatutSource statut) {
        SourceDonnees source = new SourceDonnees();
        source.setNom(nom);
        source.setUrlApi(urlApi);
        source.setUrlTest(urlTest);
        source.setTypeDonnees(type);
        source.setModeAcces(mode);
        source.setPriorite(priorite);
        source.setStatut(statut);
        return source;
    }

    private Station station(String nom, String code, double latitude, double longitude, SourceDonnees source) {
        Station station = new Station();
        station.setNom(nom);
        station.setCodeExterne(code);
        station.setLatitude(latitude);
        station.setLongitude(longitude);
        station.setStatut(StatutStation.EN_SERVICE);
        station.setSource(source);
        return station;
    }
}
