
package tn.climora.ms1localisation.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.climora.ms1localisation.dto.FavoriteRequest;
import tn.climora.ms1localisation.entity.Favorite;
import tn.climora.ms1localisation.service.FavoriteService;

import java.util.List;

@RestController
@RequestMapping("/api/favoris")
public class FavoriteController {

    private final FavoriteService favoriteService;

    public FavoriteController(FavoriteService favoriteService) {
        this.favoriteService = favoriteService;
    }

    // Ajouter un favori pour l'utilisateur connecté
    @PostMapping
    public ResponseEntity<Favorite> addFavorite(
            @Valid @RequestBody FavoriteRequest request,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        Favorite favorite = favoriteService.addFavorite(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(favorite);
    }

    // Récupérer uniquement les favoris de l'utilisateur connecté
    @GetMapping
    public ResponseEntity<List<Favorite>> getFavorites(
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return ResponseEntity.ok(
                favoriteService.getFavoritesByUser(userId)
        );
    }

    // Supprimer un favori appartenant à l'utilisateur connecté
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFavorite(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        favoriteService.deleteFavorite(id, userId);

        return ResponseEntity.noContent().build();
    }
}
