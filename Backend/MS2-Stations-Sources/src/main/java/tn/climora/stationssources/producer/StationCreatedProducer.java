
package tn.climora.stationssources.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.climora.stationssources.web.dto.StationCreatedEvent;

@Service
public class StationCreatedProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public StationCreatedProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishStationCreated(StationCreatedEvent event) {
        try {
            String message = objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    "stationCreatedQueue",
                    message
            );

            System.out.println("STATION_CREATED publié : " + message);

        } catch (JsonProcessingException e) {
            throw new RuntimeException("Erreur de conversion JSON", e);
        }
    }
}
