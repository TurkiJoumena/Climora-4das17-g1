package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.domain.RegleAlerte;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.repository.IRegleAlerteRepository;
import com.climora.alertesnotificationsservice.service.NotificationDispatcher;
import com.climora.alertesnotificationsservice.service.TexteAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class SignalementConsumer {

    private final IRegleAlerteRepository regleRepository;
    private final NotificationDispatcher dispatcher;
    private final TexteAlerteService textes;

    // Format attendu : "villeId|description"   exemple : 1|Fumée suspecte près de Nabeul
    @RabbitListener(queues = RabbitMQConfig.SIGNALEMENT_QUEUE)
    public void recevoirSignalement(String message) {
        System.out.println("=== NewWeatherReport reçu : " + message);
        int separateur = message.indexOf('|');
        if (separateur <= 0) {
            System.out.println("Signalement ignoré : format invalide");
            return;
        }
        try {
            Long villeId = Long.valueOf(message.substring(0, separateur).trim());
            String description = message.substring(separateur + 1).trim();

            Set<String> dejaNotifies = new HashSet<>();
            String texte = null;
            for (RegleAlerte regle : regleRepository.findByVilleIdAndActiveTrue(villeId)) {
                if (dejaNotifies.add(regle.getUserId())) {
                    if (texte == null) {
                        texte = "Signalement " + textes.lieu(villeId) + " : " + description;
                    }
                    dispatcher.notifier(regle.getUserId(), texte, OrigineAlerte.SIGNALEMENT, regle);
                }
            }
        } catch (NumberFormatException e) {
            System.out.println("Signalement ignoré : identifiant de ville invalide");
        }
    }
}