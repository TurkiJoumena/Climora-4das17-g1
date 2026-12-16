
package tn.climora.meteo.controller;

import org.springframework.web.bind.annotation.*;
import tn.climora.meteo.dto.CollecteDTO;
import tn.climora.meteo.dto.VilleDTO;
import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.service.MeteoMapper;
import tn.climora.meteo.service.VilleService;
import tn.climora.meteo.service.WeatherCollectionService;

import java.util.List;

@RestController
@RequestMapping("/api/meteo/collectes")
@CrossOrigin("*")
public class WeatherCollectionController {

    private final VilleService villeService;
    private final WeatherCollectionService weatherCollectionService;

    public WeatherCollectionController(
            VilleService villeService,
            WeatherCollectionService weatherCollectionService) {
        this.villeService = villeService;
        this.weatherCollectionService = weatherCollectionService;
    }

    @PostMapping("/suivies")
    public List<CollecteDTO> collectForFollowedCities() {

        List<VilleDTO> villes = villeService.getVillesSuivies();

        return villes.stream()
                .map(weatherCollectionService::collectWeather)
                .map(MeteoMapper::toDTO)
                .toList();
    }
}
