
package tn.esprit.climora_planification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.dto.MesureMeteoDTO;
import tn.esprit.climora_planification.dto.PrevisionJourResponse;
import tn.esprit.climora_planification.services.IActivityService;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/activites")
@RequiredArgsConstructor
public class ActiviteController {

    private final IActivityService activityService;

    // Planifier une activité
    @PostMapping
    public ActivitePlanifiee planActivity(
            @RequestBody ActivitePlanifiee activity,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        activity.setUserId(userId);

        return activityService.planActivity(activity);
    }

    // Consulter les activités d'un utilisateur
    @GetMapping("/me")
    public List<ActivitePlanifiee> findMyActivities(
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return activityService.findMyActivities(userId);
    }


    // Consulter une activité par ID
    @GetMapping("/{id}")
    public ActivitePlanifiee findById(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return activityService.findById(id, userId);
    }


    // Modifier une activité
    @PutMapping("/{id}")
    public ActivitePlanifiee updateActivity(
            @PathVariable Long id,
            @RequestBody ActivitePlanifiee activity,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return activityService.updateActivity(id, activity, userId);
    }


    // Annuler une activité
    @PutMapping("/{id}/cancel")
    public ActivitePlanifiee cancelActivity(
            @PathVariable Long id,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return activityService.cancelActivity(id, userId);
    }


    @GetMapping("/test-prevision/{villeId}/{date}")
    public PrevisionJourResponse testPrevision(
            @PathVariable Long villeId,
            @PathVariable LocalDate date) {

        return activityService.consulterPrevision(villeId, date);
    }

    @GetMapping("/test-meteo-actuelle/{villeId}")
    public MesureMeteoDTO testMeteoActuelle(
            @PathVariable String villeId) {
        return activityService.consulterMeteoActuelle(villeId);
    }
}
