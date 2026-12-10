package com.climora.previsions.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ForecastProducer {

    private final RabbitTemplate rabbitTemplate;

    public ForecastProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerForecastUpdated(Long villeId, LocalDateTime dateGeneration) {
        String message = "ForecastUpdated : villeId=" + villeId
            + ", dateGeneration=" + dateGeneration;
        rabbitTemplate.convertAndSend("forecastQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}
