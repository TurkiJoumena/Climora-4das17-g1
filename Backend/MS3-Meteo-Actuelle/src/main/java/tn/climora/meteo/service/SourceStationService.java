
package tn.climora.meteo.service;

import tn.climora.meteo.client.SourceClient;
import tn.climora.meteo.client.StationClient;
import tn.climora.meteo.dto.SourceDTO;
import tn.climora.meteo.dto.StationDTO;

import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;

@Service
public class SourceStationService {

    private final SourceClient sourceClient;
    private final StationClient stationClient;

    public SourceStationService(
            SourceClient sourceClient,
            StationClient stationClient
    ) {
        this.sourceClient = sourceClient;
        this.stationClient = stationClient;
    }

    public SourceDTO getActiveSource() {
        return sourceClient.getActiveSource("OBSERVATION");
    }

    // source d'observation qui marche avec des coordonnees, la plus prioritaire parmi l'active et celles de secours
    public SourceDTO getSourceParCoordonnees() {
        return sourceClient.getSources().stream()
                .filter(s -> "OBSERVATION".equalsIgnoreCase(s.getTypeDonnees()))
                .filter(s -> "COORDONNEES".equalsIgnoreCase(s.getModeAcces()))
                .filter(s -> "ACTIVE".equalsIgnoreCase(s.getStatut()) || "DISPONIBLE".equalsIgnoreCase(s.getStatut()))
                .min(Comparator.comparing(SourceDTO::getPriorite, Comparator.nullsLast(Comparator.naturalOrder())))
                .orElse(null);
    }

    public List<StationDTO> getStationsProches(
            double latitude,
            double longitude,
            double rayon
    ) {
        return stationClient.getStationsProches(
                latitude,
                longitude,
                rayon
        );
    }
}
