package tn.esprit.climora_planification.client;


import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import tn.esprit.climora_planification.dto.MesureMeteoDTO;

@FeignClient(name = "MS3-Meteo-Actuelle")
public interface MeteoActuelleClient {

    @GetMapping("/api/meteo/villes/{villeId}/actuelle")
    MesureMeteoDTO getCurrentWeather(
            @PathVariable("villeId") String villeId
    );
}