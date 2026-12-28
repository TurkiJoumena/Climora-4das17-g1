
package tn.climora.meteo.service;
import tn.climora.meteo.exception.ResourceNotFoundException;
import tn.climora.meteo.entity.MesureMeteo;
import tn.climora.meteo.repository.MesureMeteoRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class MesureMeteoService {

    private final MesureMeteoRepository mesureRepository;

    public MesureMeteoService(MesureMeteoRepository mesureRepository) {
        this.mesureRepository = mesureRepository;
    }

    // Get all measurements
    public List<MesureMeteo> getAllMesures() {
        return mesureRepository.findAll();
    }

    // Get measurement by ID
    public MesureMeteo getMesureById(String id) {
        return mesureRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Measurement not found: " + id
                        )
                );
    }

    // Get measurements by city
    public List<MesureMeteo> getMesuresByVille(String villeId) {
        return mesureRepository.findByVilleId(villeId);
    }

    // Get measurements by collection
    public List<MesureMeteo> getMesuresByCollecte(String collecteId) {
        return mesureRepository.findByCollecteId(collecteId);
    }

    // Create measurement
    public MesureMeteo createMesure(MesureMeteo mesure) {
        mesure.setDateMesure(LocalDateTime.now());
        return mesureRepository.save(mesure);
    }

    // Update measurement
    public MesureMeteo updateMesure(String id, MesureMeteo updatedMesure) {
        MesureMeteo existing = getMesureById(id);

        existing.setVilleId(updatedMesure.getVilleId());
        existing.setNomVille(updatedMesure.getNomVille());
        existing.setCollecteId(updatedMesure.getCollecteId());
        existing.setTemperature(updatedMesure.getTemperature());
        existing.setHumidite(updatedMesure.getHumidite());
        existing.setVitesseVent(updatedMesure.getVitesseVent());
        existing.setPression(updatedMesure.getPression());
        existing.setCondition(updatedMesure.getCondition());

        return mesureRepository.save(existing);
    }

    // Delete measurement
    public void deleteMesure(String id) {
        if (!mesureRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Measurement not found: " + id
            );
        }

        mesureRepository.deleteById(id);
    }
}
