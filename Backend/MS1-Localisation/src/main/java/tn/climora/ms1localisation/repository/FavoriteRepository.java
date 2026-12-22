
package tn.climora.ms1localisation.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import tn.climora.ms1localisation.entity.City;
import tn.climora.ms1localisation.entity.Favorite;

import java.util.List;
import java.util.Optional;
import org.springframework.data.repository.query.Param;
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    boolean existsByUserIdAndCity_Id(String userId, Long cityId);

    List<Favorite> findByUserIdOrderByDateAjoutDesc(String userId);

    // Recherche un favori uniquement s'il appartient à cet utilisateur
    Optional<Favorite> findByIdAndUserId(Long id, String userId);

    @Query("SELECT DISTINCT f.city FROM Favorite f WHERE f.userId = :userId")
    List<City> findFollowedCitiesByUser(@Param("userId") String userId);
}
