
package tn.climora.meteo.service;

import tn.climora.meteo.client.SourceClient;
import tn.climora.meteo.client.StationClient;
import tn.climora.meteo.dto.SourceDTO;
import tn.climora.meteo.dto.StationDTO;

import org.springframework.stereotype.Service;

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
