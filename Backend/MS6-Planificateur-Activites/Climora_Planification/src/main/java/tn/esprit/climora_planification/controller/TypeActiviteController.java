package tn.esprit.climora_planification.controller;

import io.swagger.v3.oas.annotations.tags.Tag;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.climora_planification.dto.request.TypeActiviteRequestDTO;
import tn.esprit.climora_planification.dto.response.TypeActiviteResponseDTO;
import tn.esprit.climora_planification.mapper.TypeActiviteMapper;
import tn.esprit.climora_planification.services.ITypeActService;
import org.springframework.security.access.prepost.PreAuthorize;

import java.util.List;

@RestController
@RequestMapping("/api/types-activites")
@Tag(name = "Planificateur", description = "Gestion des activités planifiées")
@RequiredArgsConstructor
public class TypeActiviteController {

    private final ITypeActService typeActService;
    private final TypeActiviteMapper mapper;

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public TypeActiviteResponseDTO create(@RequestBody TypeActiviteRequestDTO dto) {
        return mapper.toResponseDTO(
                typeActService.create(mapper.toEntity(dto))
        );
    }

    @GetMapping("/{id}")
    public TypeActiviteResponseDTO findById(@PathVariable Long id) {
        return mapper.toResponseDTO(typeActService.findById(id));
    }

    @GetMapping
    public List<TypeActiviteResponseDTO> findAll() {
        return typeActService.findAll()
                .stream()
                .map(mapper::toResponseDTO)
                .toList();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public TypeActiviteResponseDTO update(
            @PathVariable Long id,
            @RequestBody TypeActiviteRequestDTO dto) {

        return mapper.toResponseDTO(
                typeActService.update(id, mapper.toEntity(dto))
        );
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public void deleteById(@PathVariable Long id) {
        typeActService.deleteById(id);
    }
}