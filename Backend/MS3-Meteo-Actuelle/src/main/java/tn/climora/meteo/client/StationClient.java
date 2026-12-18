
package tn.climora.meteo.client;

import tn.climora.meteo.dto.StationDTO;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(
        name = "MS2-Stations-Sources",
        contextId = "stationClient"
)
public interface StationClient {

    @GetMapping("/api/stations/proches")
    List<StationDTO> getStationsProches(
            @RequestParam("lat") double latitude,
            @RequestParam("lon") double longitude,
            @RequestParam("rayon") double rayon
    );
}
