package com.climora.alertesnotificationsservice.consumer;
import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.domain.enums.OrigineAlerte;
import com.climora.alertesnotificationsservice.service.NotificationDispatcher;
import com.climora.alertesnotificationsservice.service.TexteAlerteService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PlanificationConsumer {

    private final NotificationDispatcher dispatcher;
    private final TexteAlerteService textes;

    @RabbitListener(queues = RabbitMQConfig.ALERTE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");

        // Format attendu : "userId|texte" ; sinon l'utilisateur est "inconnu"
        String userId = "inconnu";
        String texte = message;
        int separateur = message.indexOf('|');
        if (separateur > 0) {
            userId = message.substring(0, separateur).trim();
            texte = message.substring(separateur + 1).trim();
        }

        dispatcher.notifier(userId, textes.activite(texte), OrigineAlerte.ACTIVITE, null);
    }
}