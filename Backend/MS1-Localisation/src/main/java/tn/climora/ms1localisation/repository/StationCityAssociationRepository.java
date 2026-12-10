
package tn.climora.ms1localisation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import tn.climora.ms1localisation.entity.StationCityAssociation;

import java.util.Optional;

public interface StationCityAssociationRepository
        extends JpaRepository<StationCityAssociation, Long> {

    Optional<StationCityAssociation>
    findByStationId(Long stationId);
}

