
package tn.climora.meteo.controller;

import tn.climora.meteo.entity.MesureMeteo;
import tn.climora.meteo.service.MesureMeteoService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/mesures")
@CrossOrigin(origins = "*")
public class MesureMeteoController {

    private final MesureMeteoService mesureService;

    public MesureMeteoController(MesureMeteoService mesureService) {
        this.mesureService = mesureService;
    }

    @GetMapping
    public List<MesureMeteo> getAll() {
        return mesureService.getAllMesures();
    }

    @GetMapping("/{id}")
    public MesureMeteo getById(@PathVariable String id) {
        return mesureService.getMesureById(id);
    }

    @GetMapping("/ville/{villeId}")
    public List<MesureMeteo> getByVille(@PathVariable String villeId) {
        return mesureService.getMesuresByVille(villeId);
    }

    @GetMapping("/collecte/{collecteId}")
    public List<MesureMeteo> getByCollecte(@PathVariable String collecteId) {
        return mesureService.getMesuresByCollecte(collecteId);
    }

    @PostMapping
    public MesureMeteo create(@RequestBody MesureMeteo mesure) {
        return mesureService.createMesure(mesure);
    }

    @PutMapping("/{id}")
    public MesureMeteo update(
            @PathVariable String id,
            @RequestBody MesureMeteo mesure) {
        return mesureService.updateMesure(id, mesure);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable String id) {
        mesureService.deleteMesure(id);
        return "Measurement deleted successfully";
    }
}
