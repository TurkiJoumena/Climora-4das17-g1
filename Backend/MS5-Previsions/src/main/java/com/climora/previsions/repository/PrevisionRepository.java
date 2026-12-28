package com.climora.previsions.repository;

import com.climora.previsions.domain.entity.Prevision;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PrevisionRepository extends JpaRepository<Prevision, Long> {

    Optional<Prevision> findByVilleId(Long villeId);

    boolean existsByVilleId(Long villeId);

    /** Villes pour lesquelles MS5 possède déjà une prévision (à actualiser). */
    @Query("select p.villeId from Prevision p")
    List<Long> findAllVilleIds();
}
