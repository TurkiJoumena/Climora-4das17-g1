package com.climora.previsions.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FORECAST_QUEUE = "forecastQueue";

    @Bean
    public Queue forecastQueue() {
        return new Queue(FORECAST_QUEUE, true);
    }
}
