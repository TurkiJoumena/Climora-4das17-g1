package tn.climora.stationssources.producer;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.RabbitMQConfig;
import tn.climora.stationssources.web.dto.StationCreatedEvent;
import tools.jackson.databind.json.JsonMapper;

// repris du code de mariem : envoie la nouvelle station a ms1 en json
@Service
public class StationCreatedProducer {

    private final RabbitTemplate rabbitTemplate;
    private final JsonMapper jsonMapper;

    public StationCreatedProducer(RabbitTemplate rabbitTemplate, JsonMapper jsonMapper) {
        this.rabbitTemplate = rabbitTemplate;
        this.jsonMapper = jsonMapper;
    }

    public void publishStationCreated(StationCreatedEvent event) {
        String message = jsonMapper.writeValueAsString(event);
        rabbitTemplate.convertAndSend(RabbitMQConfig.STATION_CREATED_QUEUE, message);
        System.out.println("STATION_CREATED publié : " + message);
    }
}
