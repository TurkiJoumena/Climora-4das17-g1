package tn.climora.stationssources.config;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.AmqpException;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;
import tn.climora.stationssources.domain.Station;
import tn.climora.stationssources.producer.StationCreatedProducer;
import tn.climora.stationssources.repository.IStationRepository;
import tn.climora.stationssources.web.dto.StationCreatedEvent;

// au demarrage, les stations qui n'ont pas encore de ville (celles de depart, ou ajoutees pendant
// que ms1 etait arrete) sont renvoyees a ms1, qui repond avec la ville la plus proche
@Component
@RequiredArgsConstructor
public class AssociationDesStations {

    private final IStationRepository stationRepository;
    private final StationCreatedProducer stationCreatedProducer;

    @EventListener(ApplicationReadyEvent.class)
    public void demanderLesVilles() {
        for (Station station : stationRepository.findAll()) {
            if (station.getVilleId() != null) {
                continue;
            }
            try {
                stationCreatedProducer.publishStationCreated(
                        new StationCreatedEvent(station.getId(), station.getLatitude(), station.getLongitude()));
            } catch (AmqpException e) {
                System.out.println("RabbitMQ injoignable, villes des stations demandees au prochain demarrage");
                return;
            }
        }
    }
}
