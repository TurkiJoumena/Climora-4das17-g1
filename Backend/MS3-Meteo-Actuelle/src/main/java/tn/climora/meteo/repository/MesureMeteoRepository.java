
package tn.climora.meteo.repository;

import tn.climora.meteo.entity.MesureMeteo;
import org.springframework.data.mongodb.repository.MongoRepository;

import java.util.List;

public interface MesureMeteoRepository extends MongoRepository<MesureMeteo, String> {

    List<MesureMeteo> findByVilleId(String villeId);

    List<MesureMeteo> findByCollecteId(String collecteId);
}
