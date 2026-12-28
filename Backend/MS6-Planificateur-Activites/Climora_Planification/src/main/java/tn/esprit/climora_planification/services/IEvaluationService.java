
package tn.esprit.climora_planification.services;

import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.Evaluation;

import java.util.List;

public interface IEvaluationService {

    Evaluation evaluateActivity(
            ActivitePlanifiee activity,
            Double tempMin,
            Double tempMax,
            Integer probabilitePluie
    );

    List<Evaluation> findEvaluationHistory(Long activityId, String userId);
}
