package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.repository.IEvaluationRepository;
import tn.esprit.climora_planification.repository.IActiviteRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements IEvaluationService {

    private final IEvaluationRepository evaluationRepository;
    private final IActiviteRepository activiteRepository;

    @Override
    public Evaluation evaluateActivity(Long activityId) {

        ActivitePlanifiee activity = activiteRepository.findById(activityId)
                .orElseThrow(() -> new RuntimeException("Activité introuvable"));

        Evaluation evaluation = new Evaluation();

        evaluation.setActivite(activity);
        evaluation.setDateEvaluation(LocalDateTime.now());

        // TODO : calculer le score et le verdict selon la règle métier

        return evaluationRepository.save(evaluation);
    }

    @Override
    public List<Evaluation> findEvaluationHistory(Long activityId) {
        return evaluationRepository.findByActivite_Id(activityId);
    }
}