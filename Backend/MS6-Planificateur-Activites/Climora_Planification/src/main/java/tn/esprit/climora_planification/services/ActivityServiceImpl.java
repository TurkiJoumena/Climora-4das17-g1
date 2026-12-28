
package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import tn.esprit.climora_planification.client.MeteoActuelleClient;
import tn.esprit.climora_planification.client.PrevisionClient;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.domain.enume.StatutActivite;
import tn.esprit.climora_planification.domain.enume.Verdict;
import tn.esprit.climora_planification.dto.MesureMeteoDTO;
import tn.esprit.climora_planification.dto.PrevisionJourResponse;
import tn.esprit.climora_planification.exceptions.ActiviteAlreadyCancelledException;
import tn.esprit.climora_planification.exceptions.ActiviteNotFoundException;
import tn.esprit.climora_planification.exceptions.TypeActiviteNotFoundException;
import tn.esprit.climora_planification.producer.AlerteProducer;
import tn.esprit.climora_planification.repository.IActiviteRepository;
import tn.esprit.climora_planification.repository.ITypeActiviteRepository;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements IActivityService {

    private final IActiviteRepository activiteRepository;
    private final AlerteProducer alerteProducer;
    private final PrevisionClient previsionClient;
    private final MeteoActuelleClient meteoActuelleClient;
    private final IEvaluationService evaluationService;
    private final ITypeActiviteRepository typeActiviteRepository;

    @Override
    public ActivitePlanifiee planActivity(ActivitePlanifiee activity) {

        // 1. Récupérer le vrai type d'activité depuis la base
        Long typeId = activity.getTypeActivite().getId();

        var type = typeActiviteRepository.findById(typeId)
                .orElseThrow(() -> new TypeActiviteNotFoundException(
                        "Type activité introuvable avec ID : " + typeId
                ));
        activity.setTypeActivite(type);

        // 2. Récupérer les prévisions depuis MS5
        PrevisionJourResponse prevision =
                previsionClient.getPrevisionJour(
                        activity.getVilleId(),
                        activity.getDate()
                );

        // 3. Enregistrer l'activité
        activity.setStatut(StatutActivite.PLANIFIEE);
        ActivitePlanifiee savedActivity =
                activiteRepository.save(activity);

        // 4. Calculer l'évaluation
        Evaluation evaluation = evaluationService.evaluateActivity(
                savedActivity,
                prevision.tempMin(),
                prevision.tempMax(),
                prevision.probabilitePluie()
        );

        // 5. Mettre à jour le statut
        if (evaluation.getVerdict() == Verdict.FAVORABLE) {
            savedActivity.setStatut(StatutActivite.PLANIFIEE);
        } else {
            savedActivity.setStatut(StatutActivite.COMPROMISE);
        }

        ActivitePlanifiee updatedActivity =
                activiteRepository.save(savedActivity);

        // 6. Envoyer la notification RabbitMQ
        String message = "Évaluation de l'activité "
                + updatedActivity.getId()
                + " : " + evaluation.getVerdict()
                + " (score : " + evaluation.getScore() + "/100)";

        // ms4 lit "userId|texte" pour savoir qui prevenir
        alerteProducer.envoyerMessage(updatedActivity.getUserId() + "|" + message);

        return updatedActivity;
    }

    @Override
    public List<ActivitePlanifiee> findMyActivities(String userId) {
        return activiteRepository.findByUserId(userId);
    }


    @Override
    public ActivitePlanifiee findById(Long id, String userId) {

        return activiteRepository.findByIdAndUserId(id, userId)
                .orElseThrow(() ->
                        new ActiviteNotFoundException(
                                "Activité introuvable avec ID : " + id
                        ));
    }

    @Override
    public ActivitePlanifiee updateActivity(
            Long id, ActivitePlanifiee activity, String userId) {

        // 1. Retrieve the existing activity belonging to this user
        ActivitePlanifiee existing = findById(id, userId);

        // 2. Prevent modification of cancelled activities
        if (existing.getStatut() == StatutActivite.ANNULEE) {
            throw new ActiviteAlreadyCancelledException(
                    "Impossible de modifier une activité annulée."
            );
        }

        // 3. Retrieve the real activity type from the database
        Long typeId = activity.getTypeActivite().getId();

        var type = typeActiviteRepository.findById(typeId)
                .orElseThrow(() -> new TypeActiviteNotFoundException(
                        "Type activité introuvable avec ID : " + typeId
                ));

        // 4. Get new weather forecasts using the new city and date
        PrevisionJourResponse prevision =
                previsionClient.getPrevisionJour(
                        activity.getVilleId(),
                        activity.getDate()
                );

        // 5. Update the existing activity
        existing.setVilleId(activity.getVilleId());
        existing.setDate(activity.getDate());
        existing.setTypeActivite(type);

        // 6. Save the updated activity
        ActivitePlanifiee savedActivity =
                activiteRepository.save(existing);

        // 7. Recalculate the evaluation using the new information
        Evaluation evaluation = evaluationService.evaluateActivity(
                savedActivity,
                prevision.tempMin(),
                prevision.tempMax(),
                prevision.probabilitePluie()
        );

        // 8. Update the activity status according to the new verdict
        if (evaluation.getVerdict() == Verdict.FAVORABLE) {
            savedActivity.setStatut(StatutActivite.PLANIFIEE);
        } else {
            savedActivity.setStatut(StatutActivite.COMPROMISE);
        }

        ActivitePlanifiee updatedActivity =
                activiteRepository.save(savedActivity);

        // 9. Send a notification with the new evaluation
        String message = "Nouvelle évaluation de l'activité "
                + updatedActivity.getId()
                + " : " + evaluation.getVerdict()
                + " (score : " + evaluation.getScore() + "/100)";

        // ms4 lit "userId|texte" pour savoir qui prevenir
        alerteProducer.envoyerMessage(updatedActivity.getUserId() + "|" + message);

        return updatedActivity;
    }

    @Override
    public ActivitePlanifiee cancelActivity(Long id, String userId) {

        // Retrieve only an activity belonging to this user
        ActivitePlanifiee activity = findById(id, userId);

        if (activity.getStatut() == StatutActivite.ANNULEE) {
            throw new ActiviteAlreadyCancelledException(
                    "Cette activité est déjà annulée"
            );
        }

        activity.setStatut(StatutActivite.ANNULEE);

        return activiteRepository.save(activity);
    }

    @Override
    public PrevisionJourResponse consulterPrevision(Long villeId, LocalDate date) {
        return previsionClient.getPrevisionJour(villeId, date);
    }

    @Override
    public MesureMeteoDTO consulterMeteoActuelle(String villeId) {
        return meteoActuelleClient.getCurrentWeather(villeId);
    }

}
