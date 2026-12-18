package com.climora.previsions.controller;

import com.climora.previsions.service.IPrevisionService;
import com.climora.previsions.web.dto.PrevisionJourResponse;
import com.climora.previsions.web.dto.PrevisionResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import com.climora.previsions.service.VilleService;
import com.climora.previsions.web.dto.VilleDTO;
@RestController
@RequestMapping("/api/previsions")
@Tag(name = "Prévisions", description = "Prévisions météo sur 7 jours par ville")
public class PrevisionController {

    private final IPrevisionService service;
    private final VilleService villeService;

    public PrevisionController(
            IPrevisionService service,
            VilleService villeService) {
        this.service = service;
        this.villeService = villeService;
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

    @Operation(summary = "Forcer l'actualisation des prévisions (ADMIN)")
    @ApiResponse(responseCode = "202", description = "Actualisation acceptée")
    @PostMapping("/actualisations")
    public ResponseEntity<Void> actualiser() {
        service.actualiser();
        return ResponseEntity.status(HttpStatus.ACCEPTED).build();
    }

    @Operation(summary = "Supprimer une prévision (ADMIN)")
    @ApiResponse(responseCode = "204", description = "Prévision supprimée")
    @ApiResponse(responseCode = "404", description = "Prévision introuvable")
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void supprimer(@PathVariable Long id) {
        service.supprimer(id);
    }
    @GetMapping("/villes/{villeId}/localisation")
    public VilleDTO getLocalisationVille(@PathVariable Long villeId) {
        return villeService.getVille(villeId);
    }
}
