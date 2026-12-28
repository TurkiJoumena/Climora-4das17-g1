package com.climora.alertesnotificationsservice.config;
import org.springframework.amqp.core.Queue;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class RabbitMQConfig {

    public static final String ALERTE_QUEUE = "alerteQueue";
    public static final String WEATHER_QUEUE = "weatherQueue";
    public static final String FORECAST_QUEUE = "forecastQueue";
    public static final String SIGNALEMENT_QUEUE = "signalementQueue";
    public static final String STATION_UNAVAILABLE_QUEUE = "stationUnavailableQueue";
    public static final String STATION_ADDED_QUEUE = "stationAddedQueue";

    @Bean
    public Queue alerteQueue() {
        return new Queue(ALERTE_QUEUE, true);
    }

    @Bean
    public Queue weatherQueue() {
        return new Queue(WEATHER_QUEUE, true);
    }

    @Bean
    public Queue forecastQueue() {
        return new Queue(FORECAST_QUEUE, true);
    }

    @Bean
    public Queue signalementQueue() {
        return new Queue(SIGNALEMENT_QUEUE, true);
    }

    @Bean
    public Queue stationUnavailableQueue() {
        return new Queue(STATION_UNAVAILABLE_QUEUE, true);
    }

    // nouvelle station de ms2, avec sa ville trouvee par ms1
    @Bean
    public Queue stationAddedQueue() {
        return new Queue(STATION_ADDED_QUEUE, true);
    }
}