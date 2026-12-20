package com.climora.previsions.controller;

import com.climora.previsions.service.IPrevisionService;
import com.climora.previsions.web.dto.PrevisionJourResponse;
import com.climora.previsions.web.dto.PrevisionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/previsions")
@Tag(name = "Prévisions", description = "Prévisions météo sur 7 jours par ville")
public class PrevisionController {

    private final IPrevisionService service;

    public PrevisionController(IPrevisionService service) {
        this.service = service;
    }

    @Operation(summary = "Récupérer les prévisions des 7 jours d'une ville")
    @ApiResponse(responseCode = "200", description = "Prévisions trouvées")
    @ApiResponse(responseCode = "404", description = "Aucune prévision pour cette ville")
    @GetMapping("/villes/{villeId}")
    public PrevisionResponse getPrevisionsVille(@PathVariable Long villeId) {
        return service.getPrevisionsVille(villeId);
    }

    @Operation(summary = "Récupérer la prévision d'un jour précis (appelé par MS6)")
    @ApiResponse(responseCode = "200", description = "Jour trouvé")
    @ApiResponse(responseCode = "400", description = "Date invalide")
    @ApiResponse(responseCode = "404", description = "Jour ou ville introuvable")
    @GetMapping("/villes/{villeId}/jours/{date}")
    public PrevisionJourResponse getJour(
        @PathVariable Long villeId,
        @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return service.getJour(villeId, date);
    }

    @Operation(summary = "Forcer l'actualisation des prévisions (ADMIN)",
        description = "Sans paramètre : actualise toutes les villes déjà connues. "
            + "Avec villeId : actualise (ou crée) la prévision de cette ville.",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "202", description = "Actualisation acceptée")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis")
    @ApiResponse(responseCode = "404", description = "Ville inconnue de MS1")
    @ApiResponse(responseCode = "503", description = "MS1 ou MS2 indisponible")
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/actualisations")
    public ResponseEntity<Void> actualiser(@RequestParam(required = false) Long villeId) {
        service.actualiser(villeId);
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @Operation(summary = "Supprimer une prévision (ADMIN)",
        security = @SecurityRequirement(name = "bearerAuth"))
    @ApiResponse(responseCode = "204", description = "Prévision supprimée")
    @ApiResponse(responseCode = "401", description = "Jeton absent ou invalide")
    @ApiResponse(responseCode = "403", description = "Rôle ADMIN requis")
    @ApiResponse(responseCode = "404", description = "Prévision introuvable")
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
}
