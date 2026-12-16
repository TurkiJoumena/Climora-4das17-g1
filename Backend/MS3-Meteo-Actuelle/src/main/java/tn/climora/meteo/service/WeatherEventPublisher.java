
package tn.climora.meteo.service;
import tn.climora.meteo.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.climora.meteo.entity.MesureMeteo;

@Service
public class WeatherEventPublisher {

    private final RabbitTemplate rabbitTemplate;

    public WeatherEventPublisher(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void publishWeatherUpdate(MesureMeteo mesure) {

        String message = """
                Nouvelle mise a jour meteo !
                Ville: %s
                Temperature: %.1f °C
                Humidite: %.1f %%
                Vitesse du vent: %.1f km/h
                Pression: %.1f hPa
                Condition: %s
                Date: %s
                """.formatted(
                mesure.getNomVille(),
                mesure.getTemperature(),
                mesure.getHumidite(),
                mesure.getVitesseVent(),
                mesure.getPression(),
                mesure.getCondition(),
                mesure.getDateMesure()
        );

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PLANIFICATION_QUEUE,
                message
        );
    }
}
