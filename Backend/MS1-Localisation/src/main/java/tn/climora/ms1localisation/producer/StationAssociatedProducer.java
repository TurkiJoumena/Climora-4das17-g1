
package tn.climora.ms1localisation.producer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import tn.climora.ms1localisation.dto.StationAssociatedToCityEvent;

@Service
public class StationAssociatedProducer {

    private final RabbitTemplate rabbitTemplate;
    private final ObjectMapper objectMapper;

    public StationAssociatedProducer(
            RabbitTemplate rabbitTemplate,
            ObjectMapper objectMapper) {

        this.rabbitTemplate = rabbitTemplate;
        this.objectMapper = objectMapper;
    }

    public void publishAssociation(
            StationAssociatedToCityEvent event) {

        try {
            String message =
                    objectMapper.writeValueAsString(event);

            rabbitTemplate.convertAndSend(
                    "stationAssociatedQueue",
                    message
            );

            System.out.println(
                    "STATION_ASSOCIATED_TO_CITY publié : "
                            + message
            );

        } catch (JsonProcessingException e) {
            throw new RuntimeException(
                    "Erreur de conversion JSON", e
            );
        }
    }
}
