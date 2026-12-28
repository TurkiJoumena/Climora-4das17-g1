package tn.climora.stationssources.config;

import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

// files echangees avec ms1 et ms4, et exchange des changements de source pour ms3 et ms5,
// declares ici aussi avec les memes parametres que chez eux
@Configuration
public class RabbitMQConfig {

    public static final String STATION_CREATED_QUEUE = "stationCreatedQueue";
    public static final String STATION_ASSOCIATED_QUEUE = "stationAssociatedQueue";
    public static final String STATION_UNAVAILABLE_QUEUE = "stationUnavailableQueue";
    public static final String STATION_ADDED_QUEUE = "stationAddedQueue";
    public static final String SOURCE_EXCHANGE = "source.exchange";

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

    // nouvelle station avec sa ville, annoncee par ms4 a tous les utilisateurs
    @Bean
    public Queue stationAddedQueue() {
        return new Queue(STATION_ADDED_QUEUE, true);
    }

    // chaque service lie sa propre file avec la cle source.changed.OBSERVATION ou source.changed.PREVISION
    @Bean
    public TopicExchange sourceExchange() {
        return new TopicExchange(SOURCE_EXCHANGE, true, false);
    }
}
