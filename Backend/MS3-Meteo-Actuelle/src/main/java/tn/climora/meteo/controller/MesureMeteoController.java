
package tn.climora.meteo.controller;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import tn.climora.meteo.dto.MesureMeteoDTO;
import tn.climora.meteo.entity.MesureMeteo;
import tn.climora.meteo.service.MesureMeteoService;
import tn.climora.meteo.service.MeteoMapper;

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
    public List<MesureMeteoDTO> getAll() {
        return mesureService.getAllMesures()
                .stream()
                .map(mesure -> MeteoMapper.toDTO(mesure))
                .toList();
    }

    @GetMapping("/{id}")
    public MesureMeteoDTO getById(@PathVariable String id) {
        return MeteoMapper.toDTO(
                mesureService.getMesureById(id)
        );
    }

    @GetMapping("/ville/{villeId}")
    public List<MesureMeteoDTO> getByVille(
            @PathVariable String villeId) {

        return mesureService.getMesuresByVille(villeId)
                .stream()
                .map(mesure -> MeteoMapper.toDTO(mesure))
                .toList();
    }

    @GetMapping("/collecte/{collecteId}")
    public List<MesureMeteoDTO> getByCollecte(
            @PathVariable String collecteId) {

        return mesureService.getMesuresByCollecte(collecteId)
                .stream()
                .map(mesure -> MeteoMapper.toDTO(mesure))
                .toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MesureMeteoDTO create(
            @Valid @RequestBody MesureMeteoDTO dto) {

        MesureMeteo entity = MeteoMapper.toEntity(dto);

        return MeteoMapper.toDTO(
                mesureService.createMesure(entity)
        );
    }

    @PutMapping("/{id}")
    public MesureMeteoDTO update(
            @PathVariable String id,
            @Valid @RequestBody MesureMeteoDTO dto) {

        MesureMeteo entity = MeteoMapper.toEntity(dto);

        return MeteoMapper.toDTO(
                mesureService.updateMesure(id, entity)
        );
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable String id) {
        mesureService.deleteMesure(id);
    }
}
