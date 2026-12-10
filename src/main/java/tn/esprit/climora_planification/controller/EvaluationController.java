package tn.esprit.climora_planification.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.services.IEvaluationService;

import java.util.List;

@RestController
@RequestMapping("/evaluations")
@RequiredArgsConstructor
public class EvaluationController {

    private final IEvaluationService evaluationService;

    @PostMapping("/{activityId}")
    public Evaluation evaluateActivity(@PathVariable Long activityId) {
        return evaluationService.evaluateActivity(activityId);
    }

    @GetMapping("/{activityId}")
    public List<Evaluation> findEvaluationHistory(@PathVariable Long activityId) {
        return evaluationService.findEvaluationHistory(activityId);
    }
}