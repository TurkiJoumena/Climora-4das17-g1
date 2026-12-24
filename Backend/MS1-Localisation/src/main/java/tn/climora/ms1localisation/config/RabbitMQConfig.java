
package tn.climora.ms1localisation.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String STATION_CREATED_QUEUE =
            "stationCreatedQueue";

    public static final String STATION_ASSOCIATED_QUEUE =
            "stationAssociatedQueue";

    @Bean
    public Queue stationCreatedQueue() {
        return new Queue(STATION_CREATED_QUEUE, true);
    }

    @Bean
    public Queue stationAssociatedQueue() {
        return new Queue(STATION_ASSOCIATED_QUEUE, true);
    }
}
