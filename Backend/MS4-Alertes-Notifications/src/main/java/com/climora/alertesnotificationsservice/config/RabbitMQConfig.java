package com.climora.alertesnotificationsservice.config;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String PLANIFICATION_QUEUE = "planificationQueue";

    @Bean
    public Queue planificationQueue() {
        return new Queue(PLANIFICATION_QUEUE, true);
    }
}