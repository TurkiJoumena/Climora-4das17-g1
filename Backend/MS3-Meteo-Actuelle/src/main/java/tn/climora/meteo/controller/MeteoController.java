
package tn.climora.meteo.controller;
import tn.climora.meteo.MeteoActuelleApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class MeteoController {

    @GetMapping("/api/meteo/health")
    public String health() {
        return "MS3 - Meteo Actuelle is running!";
    }
}
