package tn.climora.stationssources.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class StationProducer {

    private final RabbitTemplate rabbitTemplate;

    public StationProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerNotification(String message) {
        rabbitTemplate.convertAndSend("stationUnavailableQueue", message);
        System.out.println("Notification envoyée à RabbitMQ : " + message);
    }
}