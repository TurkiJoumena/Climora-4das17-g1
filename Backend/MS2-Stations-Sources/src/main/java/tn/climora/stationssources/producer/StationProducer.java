package tn.climora.stationssources.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.RabbitMQConfig;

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

    // texte deja pret, ms4 l'envoie a tous les utilisateurs
    public void annoncerNouvelleStation(String texte) {
        rabbitTemplate.convertAndSend(RabbitMQConfig.STATION_ADDED_QUEUE, texte);
        System.out.println("Nouvelle station annoncée à MS4 : " + texte);
    }
}