package tn.climora.stationssources.consumer;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;
import tn.climora.stationssources.config.AssociationDesStations;
import tn.climora.stationssources.config.RabbitMQConfig;
import tn.climora.stationssources.producer.StationProducer;
import tn.climora.stationssources.repository.IStationRepository;
import tn.climora.stationssources.web.dto.StationAssociatedEvent;
import tools.jackson.databind.json.JsonMapper;

import java.util.Locale;

// ms1 renvoie la ville la plus proche de chaque nouvelle station
@Service
public class StationAssociatedConsumer {

    private final JsonMapper jsonMapper;
    private final IStationRepository stationRepository;
    private final StationProducer stationProducer;
    private final AssociationDesStations associationDesStations;

    public StationAssociatedConsumer(JsonMapper jsonMapper, IStationRepository stationRepository,
                                     StationProducer stationProducer, AssociationDesStations associationDesStations) {
        this.jsonMapper = jsonMapper;
        this.stationRepository = stationRepository;
        this.stationProducer = stationProducer;
        this.associationDesStations = associationDesStations;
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
            // station ajoutee par l'admin : ms4 l'annonce a tous les utilisateurs, avec la ville trouvee par ms1
            if (!associationDesStations.etaitDejaConnue(station.getId())) {
                String distance = event.distanceKm() == null ? ""
                        : ", à " + String.format(Locale.FRANCE, "%.1f", event.distanceKm()) + " km de la ville";
                stationProducer.annoncerNouvelleStation("Nouvelle station météo près de " + event.cityName()
                        + " : " + station.getNom() + " (" + station.getCodeExterne() + ")" + distance + ".");
            }
        });
    }
}
