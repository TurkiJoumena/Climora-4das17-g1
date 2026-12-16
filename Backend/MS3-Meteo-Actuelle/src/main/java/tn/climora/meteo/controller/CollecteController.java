
package tn.climora.meteo.controller;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.climora.meteo.dto.CollecteDTO;
import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.service.CollecteService;
import tn.climora.meteo.service.MeteoMapper;
import jakarta.validation.Valid;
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
    public List<CollecteDTO> getAll() {
        return collecteService.getAllCollectes()
                .stream()
                .map(collecte -> MeteoMapper.toDTO(collecte))
                .toList();
    }

    @GetMapping("/{id}")
    public CollecteDTO getById(@PathVariable String id) {
        return MeteoMapper.toDTO(
                collecteService.getCollecteById(id)
        );
    }

    @GetMapping("/ville/{villeId}")
    public List<CollecteDTO> getByVille(@PathVariable String villeId) {
        return collecteService.getCollectesByVille(villeId)
                .stream()
                .map(collecte -> MeteoMapper.toDTO(collecte))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CollecteDTO create(@Valid @RequestBody CollecteDTO dto) {
        Collecte entity = MeteoMapper.toEntity(dto);

        return MeteoMapper.toDTO(
                collecteService.createCollecte(entity)
        );
    }

    @PutMapping("/{id}")
    public CollecteDTO update(
            @PathVariable String id,
            @Valid @RequestBody CollecteDTO dto) {

        Collecte entity = MeteoMapper.toEntity(dto);

        return MeteoMapper.toDTO(
                collecteService.updateCollecte(id, entity)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        collecteService.deleteCollecte(id);
    }
}
