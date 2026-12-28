
package tn.climora.meteo.config;

import org.springframework.amqp.core.Binding;
import org.springframework.amqp.core.BindingBuilder;
import org.springframework.amqp.core.Queue;
import org.springframework.amqp.core.TopicExchange;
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

    // ms2 previent quand la source d'observation active change (meme exchange que ms5, cle OBSERVATION)
    public static final String SOURCE_EXCHANGE = "source.exchange";
    public static final String SOURCE_QUEUE = "meteo.source.queue";

    @Bean
    public TopicExchange sourceExchange() {
        return new TopicExchange(SOURCE_EXCHANGE, true, false);
    }

    @Bean
    public Queue sourceQueue() {
        return new Queue(SOURCE_QUEUE, true);
    }

    @Bean
    public Binding sourceBinding() {
        return BindingBuilder.bind(sourceQueue()).to(sourceExchange()).with("source.changed.OBSERVATION");
    }
}
