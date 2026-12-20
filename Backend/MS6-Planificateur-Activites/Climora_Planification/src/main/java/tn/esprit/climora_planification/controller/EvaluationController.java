package tn.esprit.climora_planification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.services.IEvaluationService;

import java.util.List;

@RestController
@RequestMapping("/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final IEvaluationService evaluationService;

    @GetMapping("/{activityId}")
    public List<Evaluation> findEvaluationHistory(
            @PathVariable Long activityId,
            @AuthenticationPrincipal Jwt jwt) {

        String userId = jwt.getSubject();

        return evaluationService.findEvaluationHistory(activityId, userId);
    }
}