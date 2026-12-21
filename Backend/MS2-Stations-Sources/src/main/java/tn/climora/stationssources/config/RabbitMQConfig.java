package tn.climora.stationssources.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// files echangees avec ms1, ms3, ms4 et ms5, declarees ici aussi avec les memes parametres
@Configuration
public class RabbitMQConfig {

    public static final String STATION_CREATED_QUEUE = "stationCreatedQueue";
    public static final String STATION_ASSOCIATED_QUEUE = "stationAssociatedQueue";
    public static final String STATION_UNAVAILABLE_QUEUE = "stationUnavailableQueue";
    public static final String SOURCE_OBSERVATION_QUEUE = "sourceObservationQueue";
    public static final String SOURCE_PREVISION_QUEUE = "sourcePrevisionQueue";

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

    @Bean
    public Queue sourceObservationQueue() {
        return new Queue(SOURCE_OBSERVATION_QUEUE, true);
    }

    @Bean
    public Queue sourcePrevisionQueue() {
        return new Queue(SOURCE_PREVISION_QUEUE, true);
    }
}
