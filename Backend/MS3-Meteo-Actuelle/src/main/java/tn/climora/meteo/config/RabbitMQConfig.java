
package tn.climora.meteo.config;

import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    // Existing communication with MS6
    public static final String PLANIFICATION_QUEUE =
            "planificationQueue";

    // New communication with MS4
    public static final String WEATHER_QUEUE =
            "weatherQueue";

    @Bean
    public Queue planificationQueue() {
        return new Queue(PLANIFICATION_QUEUE, true);
    }

    @Bean
    public Queue weatherQueue() {
        return new Queue(WEATHER_QUEUE, true);
    }
}
