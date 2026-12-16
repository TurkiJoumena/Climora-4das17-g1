
package tn.climora.meteo.controller;

import tn.climora.meteo.dto.VilleDTO;
import tn.climora.meteo.service.VilleService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/meteo/villes")
public class VilleController {

    private final VilleService villeService;

    public VilleController(VilleService villeService) {
        this.villeService = villeService;
    }

    @GetMapping("/suivies")
    public List<VilleDTO> getVillesSuivies() {
        return villeService.getVillesSuivies();
    }
}
