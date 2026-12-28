package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.service.SeuilService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class PrevisionConsumer {

    private final SeuilService seuilService;

    // Format attendu : "villeId|temperaturePrevue|ventPrevu"   exemple : 1|40|15
    @RabbitListener(queues = RabbitMQConfig.FORECAST_QUEUE)
    public void recevoirPrevision(String message) {
        System.out.println("=== ForecastUpdated reçu : " + message);
        String[] parties = message.split("\\|");
        if (parties.length < 3) {
            System.out.println("Message de prévision ignoré : format invalide");
            return;
        }
        try {
            seuilService.verifier("Prévision",
                    Long.valueOf(parties[0].trim()),
                    Double.parseDouble(parties[1].trim()),
                    Double.parseDouble(parties[2].trim()));
        } catch (NumberFormatException e) {
            System.out.println("Message de prévision ignoré : nombre invalide");
        }
    }
}