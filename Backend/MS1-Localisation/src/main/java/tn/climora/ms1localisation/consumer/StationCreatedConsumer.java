
package tn.climora.ms1localisation.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Service;

import tn.climora.ms1localisation.config.RabbitMQConfig;
import tn.climora.ms1localisation.dto.StationCreatedEvent;
import tn.climora.ms1localisation.dto.StationAssociatedToCityEvent;
import tn.climora.ms1localisation.entity.StationCityAssociation;
import tn.climora.ms1localisation.producer.StationAssociatedProducer;
import tn.climora.ms1localisation.service.StationAssociationService;

@Service
public class StationCreatedConsumer {

    private final StationAssociationService associationService;
    private final StationAssociatedProducer associatedProducer;
    private final ObjectMapper objectMapper;

    public StationCreatedConsumer(
            StationAssociationService associationService,
            StationAssociatedProducer associatedProducer,
            ObjectMapper objectMapper) {

        this.associationService = associationService;
        this.associatedProducer = associatedProducer;
        this.objectMapper = objectMapper;
    }

    @RabbitListener(
            queues = RabbitMQConfig.STATION_CREATED_QUEUE
    )
    public void receiveStationCreated(String message)
            throws Exception {

        System.out.println("Nouvel événement STATION_CREATED reçu");

        // 1. Convertir le JSON en DTO
        StationCreatedEvent event =
                objectMapper.readValue(
                        message,
                        StationCreatedEvent.class
                );

        // 2. Associer la station à la ville la plus proche
        StationCityAssociation association =
                associationService.associateStationToCity(event);

        // 3. Afficher le résultat
        System.out.println(
                "Station " + association.getStationId()
                        + " associée à la ville "
                        + association.getCity().getName()
        );

        // 4. Construire l'événement STATION_ASSOCIATED_TO_CITY
        StationAssociatedToCityEvent result =
                new StationAssociatedToCityEvent(
                        association.getStationId(),
                        association.getCity().getId(),
                        association.getCity().getName(),
                        association.getCity().getCountry(),
                        association.getDistanceKm()
                );

        // 5. Publier l'événement dans RabbitMQ
        associatedProducer.publishAssociation(result);

        System.out.println(
                "Événement STATION_ASSOCIATED_TO_CITY publié avec succès"
        );
    }
}
