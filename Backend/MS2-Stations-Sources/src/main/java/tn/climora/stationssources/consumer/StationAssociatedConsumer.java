package tn.climora.stationssources.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.RabbitMQConfig;
import tn.climora.stationssources.web.dto.StationAssociatedEvent;
import tools.jackson.databind.json.JsonMapper;

// ms1 renvoie la ville la plus proche de chaque nouvelle station
@Service
public class StationAssociatedConsumer {

    private final JsonMapper jsonMapper;

    public StationAssociatedConsumer(JsonMapper jsonMapper) {
        this.jsonMapper = jsonMapper;
    }

    @RabbitListener(queues = RabbitMQConfig.STATION_ASSOCIATED_QUEUE)
    public void recevoirAssociation(String message) {
        StationAssociatedEvent event = jsonMapper.readValue(message, StationAssociatedEvent.class);
        System.out.println("Station " + event.stationId() + " associée à la ville " + event.cityName()
                + " (" + event.country() + "), à " + event.distanceKm() + " km");
    }
}
