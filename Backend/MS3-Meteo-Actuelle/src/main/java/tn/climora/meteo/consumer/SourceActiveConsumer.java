package tn.climora.meteo.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.climora.meteo.config.RabbitMQConfig;

// message de ms2 quand la source d'observation active change (bascule automatique ou choix de l'admin)
// ms3 redemande la source active a ms2 a chaque collecte : le message sert a le savoir tout de suite
@Service
public class SourceActiveConsumer {

    @RabbitListener(queues = RabbitMQConfig.SOURCE_QUEUE)
    public void recevoirChangement(String message) {
        System.out.println("===========================");
        System.out.println(" SOURCE OBSERVATION CHANGEE ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
