
package tn.climora.meteo.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import tn.climora.meteo.dto.MesureMeteoDTO;
import tn.climora.meteo.entity.MesureMeteo;
import tn.climora.meteo.service.MesureMeteoService;
import tn.climora.meteo.service.MeteoMapper;

import java.util.Comparator;
import java.util.List;

@RestController
@RequestMapping("/api/meteo")
@CrossOrigin("*")
public class CurrentWeatherController {

    private final MesureMeteoService mesureMeteoService;

    public CurrentWeatherController(
            MesureMeteoService mesureMeteoService) {
        this.mesureMeteoService = mesureMeteoService;
    }

    @GetMapping("/villes/{villeId}/actuelle")
    public ResponseEntity<MesureMeteoDTO> getCurrentWeather(
            @PathVariable String villeId) {

        List<MesureMeteo> mesures =
                mesureMeteoService.getMesuresByVille(villeId);

        return mesures.stream()
                .max(Comparator.comparing(
                        MesureMeteo::getDateMesure,
                        Comparator.nullsFirst(Comparator.naturalOrder())))
                .map(MeteoMapper::toDTO)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }
}
