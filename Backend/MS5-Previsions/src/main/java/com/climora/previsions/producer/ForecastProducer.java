package com.climora.previsions.producer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.AmqpException;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
public class ForecastProducer {

    private static final Logger log = LoggerFactory.getLogger(ForecastProducer.class);

    private final RabbitTemplate rabbitTemplate;
    private final String exchange;
    private final String routingKey;

    public ForecastProducer(RabbitTemplate rabbitTemplate,
                            @Value("${climora.rabbit.forecast-exchange:forecast.exchange}") String exchange,
                            @Value("${climora.rabbit.forecast-routing-key:forecast.updated}") String routingKey) {
        this.rabbitTemplate = rabbitTemplate;
        this.exchange = exchange;
        this.routingKey = routingKey;
    }

    // ms4 lit "villeId|temperature|vent" : temperature max des prochains jours, 0 pour le vent (pas prevu ici)
    public void envoyerForecastUpdated(Long villeId, Double temperatureMax) {
        if (temperatureMax == null) {
            log.warn("Aucune température prévue pour la ville {} : rien publié", villeId);
            return;
        }
        String message = villeId + "|" + temperatureMax + "|0";
        try {
            rabbitTemplate.convertAndSend(exchange, routingKey, message);
            log.info("Événement publié dans RabbitMQ [{} / {}] : {}", exchange, routingKey, message);
        } catch (AmqpException e) {
            log.error("Échec de publication de ForecastUpdated pour la ville {} : {}", villeId, e.getMessage());
        }
    }
}
