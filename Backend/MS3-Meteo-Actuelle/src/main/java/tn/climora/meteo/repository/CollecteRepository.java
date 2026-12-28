
package tn.climora.meteo.repository;
import tn.climora.meteo.enums.StatutCollecte;
import tn.climora.meteo.entity.Collecte;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface CollecteRepository extends MongoRepository<Collecte, String> {

    List<Collecte> findByVilleId(String villeId);

    List<Collecte> findByStatut(StatutCollecte statut);}
