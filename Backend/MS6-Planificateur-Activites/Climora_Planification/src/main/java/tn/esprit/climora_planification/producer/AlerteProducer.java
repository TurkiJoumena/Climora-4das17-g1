package tn.esprit.climora_planification.producer;


import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

@Service
public class AlerteProducer {

    private final RabbitTemplate rabbitTemplate;

    public AlerteProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void envoyerMessage(String message) {
        rabbitTemplate.convertAndSend("alerteQueue", message);

        System.out.println("Message envoyé : " + message);
    }
}
