package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import com.climora.alertesnotificationsservice.service.SeuilService;
import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class MeteoConsumer {

    private final SeuilService seuilService;

    // Format attendu : "villeId|temperature|vent"   exemple : 1|38.5|20
    @RabbitListener(queues = RabbitMQConfig.WEATHER_QUEUE)
    public void recevoirMesure(String message) {
        System.out.println("=== WeatherUpdated reçu : " + message);
        String[] parties = message.split("\\|");
        if (parties.length < 3) {
            System.out.println("Message météo ignoré : format invalide");
            return;
        }
        try {
            seuilService.verifier("Alerte",
                    Long.valueOf(parties[0].trim()),
                    Double.parseDouble(parties[1].trim()),
                    Double.parseDouble(parties[2].trim()));
        } catch (NumberFormatException e) {
            System.out.println("Message météo ignoré : nombre invalide");
        }
    }
}