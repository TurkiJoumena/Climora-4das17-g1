
package tn.esprit.climora_planification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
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
            @RequestBody ActivitePlanifiee activity) {
        return activityService.planActivity(activity);
    }

    // Consulter les activités d'un utilisateur
    @GetMapping
    public List<ActivitePlanifiee> findMyActivities(
            @RequestParam String userId) {
        return activityService.findMyActivities(userId);
    }

    // Consulter une activité par ID
    @GetMapping("/{id}")
    public ActivitePlanifiee findById(@PathVariable Long id) {
        return activityService.findById(id);
    }

    // Modifier une activité
    @PutMapping("/{id}")
    public ActivitePlanifiee updateActivity(
            @PathVariable Long id,
            @RequestBody ActivitePlanifiee activity) {
        return activityService.updateActivity(id, activity);
    }

    // Annuler une activité
    @PutMapping("/{id}/cancel")
    public ActivitePlanifiee cancelActivity(@PathVariable Long id) {
        return activityService.cancelActivity(id);
    }

    @GetMapping("/test-prevision/{villeId}/{date}")
    public PrevisionJourResponse testPrevision(
            @PathVariable Long villeId,
            @PathVariable LocalDate date) {

        return activityService.consulterPrevision(villeId, date);
    }
}
