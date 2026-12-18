
package tn.climora.meteo.controller;

import tn.climora.meteo.dto.SourceDTO;
import tn.climora.meteo.dto.StationDTO;
import tn.climora.meteo.service.SourceStationService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/meteo")
@CrossOrigin(origins = "*")
public class SourceStationController {

    private final SourceStationService sourceStationService;

    public SourceStationController(
            SourceStationService sourceStationService
    ) {
        this.sourceStationService = sourceStationService;
    }

    @GetMapping("/sources/active")
    public SourceDTO getActiveSource() {
        return sourceStationService.getActiveSource();
    }

    @GetMapping("/stations/proches")
    public List<StationDTO> getStationsProches(
            @RequestParam double lat,
            @RequestParam double lon,
            @RequestParam(defaultValue = "50.0") double rayon
    ) {
        return sourceStationService.getStationsProches(
                lat,
                lon,
                rayon
        );
    }
}
