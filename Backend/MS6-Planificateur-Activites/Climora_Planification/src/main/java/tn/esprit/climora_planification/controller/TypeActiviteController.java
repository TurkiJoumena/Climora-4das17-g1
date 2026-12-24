
package tn.esprit.climora_planification.controller;

import io.swagger.v3.oas.annotations.tags.Tag;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.services.ITypeActService;

import java.util.List;

@RestController
@RequestMapping("/types-activites")
@Tag(
        name = "Planificateur",
        description = "Gestion des activités planifiées"
)
@RequiredArgsConstructor
public class TypeActiviteController {

    private final ITypeActService typeActService;

    @PostMapping
    @Operation(summary = "Créer un type d'activité")
    @ApiResponse(responseCode = "200", description = "Type d'activité créé")
    public TypeActivite create(@RequestBody TypeActivite typeActivite) {
        return typeActService.create(typeActivite);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Récupérer un type d'activité par ID")
    @ApiResponse(responseCode = "200", description = "Type d'activité trouvé")
    public TypeActivite findById(@PathVariable Long id) {
        return typeActService.findById(id);
    }

    @GetMapping
    @Operation(summary = "Récupérer tous les types d'activités")
    @ApiResponse(responseCode = "200", description = "Liste récupérée avec succès")
    public List<TypeActivite> findAll() {
        return typeActService.findAll();
    }

    @PutMapping("/{id}")
    @Operation(summary = "Modifier un type d'activité")
    @ApiResponse(responseCode = "200", description = "Type d'activité modifié")
    public TypeActivite update(@PathVariable Long id,
                               @RequestBody TypeActivite typeActivite) {
        return typeActService.update(id, typeActivite);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Supprimer un type d'activité par ID")
    @ApiResponse(responseCode = "200", description = "Type d'activité supprimé")
    public void deleteById(@PathVariable Long id) {
        typeActService.deleteById(id);
    }
}
