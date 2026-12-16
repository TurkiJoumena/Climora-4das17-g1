
package tn.climora.meteo.controller;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.web.bind.annotation.*;

import tn.climora.meteo.config.RabbitMQConfig;

@RestController
@RequestMapping("/api/meteo/rabbitmq")
public class RabbitMQTestController {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQTestController(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @PostMapping("/test")
    public String testRabbitMQ() {

        String message =
                "TEST MS3: RabbitMQ connection is working!";

        rabbitTemplate.convertAndSend(
                RabbitMQConfig.PLANIFICATION_QUEUE,
                message
        );

        return "Message successfully sent to RabbitMQ: " + message;
    }
}
