package com.climora.alertesnotificationsservice.consumer;

import com.climora.alertesnotificationsservice.config.RabbitMQConfig;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

// message de ms2 quand une station passe en maintenance ou hors service
@Service
public class StationConsumer {

    @RabbitListener(queues = RabbitMQConfig.STATION_UNAVAILABLE_QUEUE)
    public void recevoirNotification(String message) {
        System.out.println("===========================");
        System.out.println("    NOUVELLE NOTIFICATION   ");
        System.out.println("===========================");
        System.out.println(message);
        System.out.println("===========================");
    }
}
