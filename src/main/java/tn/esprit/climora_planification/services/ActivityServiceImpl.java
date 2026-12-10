package tn.esprit.climora_planification.services;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.enume.StatutActivite;
import tn.esprit.climora_planification.producer.AlerteProducer;
import tn.esprit.climora_planification.repository.IActiviteRepository;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityServiceImpl implements IActivityService {

    private final IActiviteRepository activiteRepository;
    private final AlerteProducer alerteProducer;

    @Override
    public ActivitePlanifiee planActivity(ActivitePlanifiee activity) {

        activity.setStatut(StatutActivite.PLANIFIEE);

        // Enregistrer l'activité dans la base de données
        ActivitePlanifiee savedActivity = activiteRepository.save(activity);

        // Envoyer une notification via RabbitMQ
        String message = "Nouvelle activité planifiée pour l'utilisateur "
                + savedActivity.getUserId();

        alerteProducer.envoyerMessage(message);

        return savedActivity;
    }

    @Override
    public List<ActivitePlanifiee> findMyActivities(String userId) {
        return activiteRepository.findByUserId(userId);
    }

    @Override
    public ActivitePlanifiee findById(Long id) {
        return activiteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Activité introuvable"));
    }

    @Override
    public ActivitePlanifiee updateActivity(Long id, ActivitePlanifiee activity) {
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
        activity.setStatut(StatutActivite.ANNULEE);

        return activiteRepository.save(activity);
    }
}