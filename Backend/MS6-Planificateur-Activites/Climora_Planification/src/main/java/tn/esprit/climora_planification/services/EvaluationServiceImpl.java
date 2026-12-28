
package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.domain.enume.Verdict;
import tn.esprit.climora_planification.exceptions.ActiviteNotFoundException;
import tn.esprit.climora_planification.exceptions.TypeActiviteNotFoundException;
import tn.esprit.climora_planification.repository.IActiviteRepository;
import tn.esprit.climora_planification.repository.IEvaluationRepository;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class EvaluationServiceImpl implements IEvaluationService {

    private final IEvaluationRepository evaluationRepository;
    private final IActiviteRepository activiteRepository;

    @Override
    public Evaluation evaluateActivity(
            ActivitePlanifiee activity,
            Double tempMin,
            Double tempMax,
            Integer probabilitePluie) {

        TypeActivite type = activity.getTypeActivite();

        if (type == null) {
            throw new TypeActiviteNotFoundException(
                    "Impossible d'évaluer : type d'activité introuvable"
            );
        }

        int score = 0;

        // Température minimale : 30 points
        if (tempMin != null && type.getTempMin() != null
                && tempMin >= type.getTempMin()) {
            score += 30;
        }

        // Température maximale : 30 points
        if (tempMax != null && type.getTempMax() != null
                && tempMax <= type.getTempMax()) {
            score += 30;
        }

        // Probabilité de pluie : 40 points
        if (probabilitePluie != null
                && type.getProbabilitePluieMax() != null
                && probabilitePluie <= type.getProbabilitePluieMax()) {
            score += 40;
        }

        Verdict verdict;

        if (score >= 80) {
            verdict = Verdict.FAVORABLE;
        } else if (score >= 50) {
            verdict = Verdict.RISQUE;
        } else {
            verdict = Verdict.DECONSEILLE;
        }

        Evaluation evaluation = new Evaluation();
        evaluation.setActivite(activity);
        evaluation.setScore(score);
        evaluation.setVerdict(verdict);
        evaluation.setDateEvaluation(LocalDateTime.now());

        return evaluationRepository.save(evaluation);
    }

    @Override
    public List<Evaluation> findEvaluationHistory(Long activityId, String userId) {

        // Verify that the activity belongs to the authenticated user
        activiteRepository.findByIdAndUserId(activityId, userId)
                .orElseThrow(() -> new ActiviteNotFoundException(
                        "Activité introuvable avec ID : " + activityId
                ));

        // If ownership is verified, retrieve the evaluation history
        return evaluationRepository.findByActivite_Id(activityId);
    }
}
