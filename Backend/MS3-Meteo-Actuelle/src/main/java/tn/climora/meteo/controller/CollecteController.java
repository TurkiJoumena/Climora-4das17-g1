
package tn.climora.meteo.controller;

import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.service.CollecteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/collectes")
@CrossOrigin(origins = "*")
public class CollecteController {

    private final CollecteService collecteService;

    public CollecteController(CollecteService collecteService) {
        this.collecteService = collecteService;
    }

    @GetMapping
    public List<Collecte> getAll() {
        return collecteService.getAllCollectes();
    }

    @GetMapping("/{id}")
    public Collecte getById(@PathVariable String id) {
        return collecteService.getCollecteById(id);
    }

    @GetMapping("/ville/{villeId}")
    public List<Collecte> getByVille(@PathVariable String villeId) {
        return collecteService.getCollectesByVille(villeId);
    }

    @PostMapping
    public Collecte create(@RequestBody Collecte collecte) {
        return collecteService.createCollecte(collecte);
    }

    @PutMapping("/{id}")
    public Collecte update(
            @PathVariable String id,
            @RequestBody Collecte collecte) {
        return collecteService.updateCollecte(id, collecte);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable String id) {
        collecteService.deleteCollecte(id);
        return "Collecte deleted successfully";
    }
}
