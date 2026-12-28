package tn.climora.stationssources.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.RabbitMQConfig;
import tn.climora.stationssources.repository.IStationRepository;
import tn.climora.stationssources.web.dto.StationAssociatedEvent;
import tools.jackson.databind.json.JsonMapper;

// ms1 renvoie la ville la plus proche de chaque nouvelle station
@Service
public class StationAssociatedConsumer {

    private final JsonMapper jsonMapper;
    private final IStationRepository stationRepository;

    public StationAssociatedConsumer(JsonMapper jsonMapper, IStationRepository stationRepository) {
        this.jsonMapper = jsonMapper;
        this.stationRepository = stationRepository;
    }

    @RabbitListener(queues = RabbitMQConfig.STATION_ASSOCIATED_QUEUE)
    public void recevoirAssociation(String message) {
        StationAssociatedEvent event = jsonMapper.readValue(message, StationAssociatedEvent.class);
        System.out.println("Station " + event.stationId() + " associée à la ville " + event.cityName()
                + " (" + event.country() + "), à " + event.distanceKm() + " km");
        // la ville reste sur la station : si elle tombe en panne, ms4 sait quelle ville prevenir
        stationRepository.findById(event.stationId()).ifPresent(station -> {
            station.setVilleId(event.cityId());
            station.setVilleNom(event.cityName());
            stationRepository.save(station);
        });
    }
}
