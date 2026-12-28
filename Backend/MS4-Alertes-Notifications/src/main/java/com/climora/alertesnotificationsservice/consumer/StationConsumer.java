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

// message de ms2 quand une station passe en maintenance ou hors service : "villeId|texte"
// chaque utilisateur qui a une alerte sur la ville de la station recoit une notification
@Service
@RequiredArgsConstructor
public class StationConsumer {

    private final IRegleAlerteRepository regleRepository;
    private final NotificationDispatcher dispatcher;
    private final TexteAlerteService textes;

    @RabbitListener(queues = RabbitMQConfig.STATION_UNAVAILABLE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");

        int separateur = message.indexOf('|');
        if (separateur <= 0) {
            // station sans ville connue : personne a prevenir
            return;
        }
        try {
            Long villeId = Long.valueOf(message.substring(0, separateur).trim());
            String texte = textes.station(villeId, message.substring(separateur + 1).trim());
            Set<String> dejaNotifies = new HashSet<>();
            for (RegleAlerte regle : regleRepository.findByVilleIdAndActiveTrue(villeId)) {
                if (dejaNotifies.add(regle.getUserId())) {
                    dispatcher.notifier(regle.getUserId(), texte, OrigineAlerte.STATION, regle);
                }
            }
            System.out.println("Station indisponible : " + dejaNotifies.size() + " utilisateur(s) prévenu(s)");
        } catch (NumberFormatException e) {
            System.out.println("Message de station ignoré : identifiant de ville invalide");
        }
    }
}
