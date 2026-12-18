
package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import tn.esprit.climora_planification.client.PrevisionClient;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.domain.enume.StatutActivite;
import tn.esprit.climora_planification.domain.enume.Verdict;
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

        alerteProducer.envoyerMessage(message);

        return updatedActivity;
    }

    @Override
    public List<ActivitePlanifiee> findMyActivities(String userId) {
        return activiteRepository.findByUserId(userId);
    }

    @Override
    public ActivitePlanifiee findById(Long id) {
        return activiteRepository.findById(id)
                .orElseThrow(() ->
                        new ActiviteNotFoundException(
                                "Activité introuvable avec ID : " + id
                        ));
    }

    @Override
    public ActivitePlanifiee updateActivity(
            Long id, ActivitePlanifiee activity) {

        ActivitePlanifiee existing = findById(id);
        existing.setUserId(activity.getUserId());
        existing.setVilleId(activity.getVilleId());
        existing.setDate(activity.getDate());
        existing.setTypeActivite(activity.getTypeActivite());

        return activiteRepository.save(existing);
    }

    @Override
    public ActivitePlanifiee cancelActivity(Long id) {
        ActivitePlanifiee activity = findById(id);

        if (activity.getStatut() == StatutActivite.ANNULEE) {
            throw new ActiviteAlreadyCancelledException(
                    "Cette activité est déjà annulée"
            );
        }

        activity.setStatut(StatutActivite.ANNULEE);
        return activiteRepository.save(activity);
    }

    public PrevisionJourResponse consulterPrevision(
            Long villeId, LocalDate date) {
        return previsionClient.getPrevisionJour(villeId, date);
    }
}
