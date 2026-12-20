package tn.esprit.climora_planification.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;

import java.util.List;
import java.util.Optional;

public interface IActiviteRepository extends JpaRepository<ActivitePlanifiee, Long> {

    List<ActivitePlanifiee> findByUserId(String userId);

    Optional<ActivitePlanifiee> findByIdAndUserId(
            Long id, String userId);

    boolean existsByTypeActivite_Id(Long typeActiviteId);

}
