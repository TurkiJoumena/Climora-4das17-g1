
package tn.climora.meteo.service;

import tn.climora.meteo.entity.MesureMeteo;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.util.Locale;

@Service
public class WeatherEventPublisher {

    private static final String WEATHER_QUEUE = "weatherQueue";

    private final RabbitTemplate rabbitTemplate;

    public WeatherEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishWeatherUpdate(MesureMeteo mesure) {

        // point decimal quelle que soit la langue du pc : ms4 lit 15.2, pas 15,2
        String message = String.format(
                Locale.ROOT,
                "%s|%.1f|%.1f",
                mesure.getVilleId(),
                mesure.getTemperature(),
                mesure.getVitesseVent()
        );

        rabbitTemplate.convertAndSend(WEATHER_QUEUE, message);

        System.out.println(
                "Weather event sent to MS4: " + message
        );
    }
}
