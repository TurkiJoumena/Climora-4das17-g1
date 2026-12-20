package com.climora.previsions.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String FORECAST_QUEUE = "forecastQueue";

    // ---- Événement publié : ForecastUpdated ----
    @Bean
    public TopicExchange forecastExchange(
        @Value("${climora.rabbit.forecast-exchange:forecast.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    public Queue forecastQueue() {
        return new Queue(FORECAST_QUEUE, true);
    }

    @Bean
    public Binding forecastBinding(Queue forecastQueue, TopicExchange forecastExchange,
                                   @Value("${climora.rabbit.forecast-routing-key:forecast.updated}") String routingKey) {
        return BindingBuilder.bind(forecastQueue).to(forecastExchange).with(routingKey);
    }

    // ---- Événement consommé : SourceActiveChanged ----
    @Bean
    public TopicExchange sourceExchange(
        @Value("${climora.rabbit.source-exchange:source.exchange}") String name) {
        return new TopicExchange(name, true, false);
    }

    @Bean
    public Queue sourceQueue(
        @Value("${climora.rabbit.source-queue:previsions.source.queue}") String name) {
        return new Queue(name, true);
    }

    @Bean
    public Binding sourceBinding(Queue sourceQueue, TopicExchange sourceExchange,
                                 @Value("${climora.rabbit.source-routing-key:source.changed.PREVISION}") String routingKey) {
        return BindingBuilder.bind(sourceQueue).to(sourceExchange).with(routingKey);
    }
}
