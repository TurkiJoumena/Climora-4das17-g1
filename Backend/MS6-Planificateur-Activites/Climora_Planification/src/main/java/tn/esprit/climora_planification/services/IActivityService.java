
package tn.esprit.climora_planification.services;

import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.dto.MesureMeteoDTO;
import tn.esprit.climora_planification.dto.PrevisionJourResponse;

import java.time.LocalDate;
import java.util.List;

public interface IActivityService {

    ActivitePlanifiee planActivity(ActivitePlanifiee activity);

    List<ActivitePlanifiee> findMyActivities(String userId);

    ActivitePlanifiee findById(Long id, String userId);

    ActivitePlanifiee updateActivity(
            Long id, ActivitePlanifiee activity, String userId);

    ActivitePlanifiee cancelActivity(Long id, String userId);

    PrevisionJourResponse consulterPrevision(
            Long villeId, LocalDate date);

    MesureMeteoDTO consulterMeteoActuelle(String villeId);

}
