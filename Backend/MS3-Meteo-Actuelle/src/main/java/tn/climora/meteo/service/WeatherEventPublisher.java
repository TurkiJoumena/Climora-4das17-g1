
package tn.climora.meteo.service;

import tn.climora.meteo.entity.MesureMeteo;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class WeatherEventPublisher {

    private static final String WEATHER_QUEUE = "weatherQueue";

    private final RabbitTemplate rabbitTemplate;

    public WeatherEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishWeatherUpdate(MesureMeteo mesure) {

        String message = String.format(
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
