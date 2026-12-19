package tn.climora.stationssources.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// files echangees avec ms1 et ms4, declarees ici aussi avec les memes parametres
@Configuration
public class RabbitMQConfig {

    public static final String STATION_CREATED_QUEUE = "stationCreatedQueue";
    public static final String STATION_ASSOCIATED_QUEUE = "stationAssociatedQueue";
    public static final String STATION_UNAVAILABLE_QUEUE = "stationUnavailableQueue";

    @Bean
    public Queue stationCreatedQueue() {
        return new Queue(STATION_CREATED_QUEUE, true);
    }

    @Bean
    public Queue stationAssociatedQueue() {
        return new Queue(STATION_ASSOCIATED_QUEUE, true);
    }

    @Bean
    public Queue stationUnavailableQueue() {
        return new Queue(STATION_UNAVAILABLE_QUEUE, true);
    }
}
