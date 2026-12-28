
package tn.climora.ms1localisation.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import tn.climora.ms1localisation.dto.StationCreatedEvent;
import tn.climora.ms1localisation.entity.City;
import tn.climora.ms1localisation.entity.StationCityAssociation;
import tn.climora.ms1localisation.repository.CityRepository;
import tn.climora.ms1localisation.repository.StationCityAssociationRepository;

import java.util.Comparator;
import java.util.List;

@Service
public class StationAssociationService {

    private final CityRepository cityRepository;
    private final StationCityAssociationRepository associationRepository;

    public StationAssociationService(
            CityRepository cityRepository,
            StationCityAssociationRepository associationRepository) {

        this.cityRepository = cityRepository;
        this.associationRepository = associationRepository;
    }

    @Transactional
    public StationCityAssociation associateStationToCity(
            StationCreatedEvent event) {

        // 1. Charger toutes les villes
        List<City> cities = cityRepository.findAll();

        if (cities.isEmpty()) {
            throw new IllegalStateException(
                    "Aucune ville disponible dans MS1"
            );
        }

        // 2. Trouver la ville la plus proche
        City nearestCity = cities.stream()
                .min(Comparator.comparingDouble(city ->
                        calculateDistance(
                                event.getLatitude(),
                                event.getLongitude(),
                                city.getLatitude(),
                                city.getLongitude()
                        )
                ))
                .orElseThrow();

        // 3. Calculer la distance
        double distance = calculateDistance(
                event.getLatitude(),
                event.getLongitude(),
                nearestCity.getLatitude(),
                nearestCity.getLongitude()
        );

        // 4. Vérifier si une association existe déjà
        StationCityAssociation association =
                associationRepository
                        .findByStationId(event.getStationId())
                        .orElse(new StationCityAssociation());

        // 5. Mettre à jour l'association
        association.setStationId(event.getStationId());
        association.setCity(nearestCity);
        association.setDistanceKm(distance);

        // 6. Sauvegarder dans H2
        return associationRepository.save(association);
    }

    private double calculateDistance(
            double lat1,
            double lon1,
            double lat2,
            double lon2) {

        double earthRadius = 6371.0;

        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);

        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2)
                        + Math.cos(Math.toRadians(lat1))
                        * Math.cos(Math.toRadians(lat2))
                        * Math.sin(dLon / 2)
                        * Math.sin(dLon / 2);

        double c = 2 * Math.atan2(
                Math.sqrt(a),
                Math.sqrt(1 - a)
        );

        return earthRadius * c;
    }
}
