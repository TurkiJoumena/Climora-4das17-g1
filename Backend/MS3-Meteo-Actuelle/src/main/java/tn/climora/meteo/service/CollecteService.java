
package tn.climora.meteo.service;

import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.enums.StatutCollecte;
import tn.climora.meteo.repository.CollecteRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CollecteService {

    private final CollecteRepository collecteRepository;

    public CollecteService(CollecteRepository collecteRepository) {
        this.collecteRepository = collecteRepository;
    }

    // Get all collections
    public List<Collecte> getAllCollectes() {
        return collecteRepository.findAll();
    }

    // Get collection by ID
    public Collecte getCollecteById(String id) {
        return collecteRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Collecte not found: " + id));
    }

    // Get collections by city
    public List<Collecte> getCollectesByVille(String villeId) {
        return collecteRepository.findByVilleId(villeId);
    }

    // Create collection
    public Collecte createCollecte(Collecte collecte) {
        collecte.setDateCollecte(LocalDateTime.now());
        collecte.setStatut(StatutCollecte.EN_ATTENTE);
        return collecteRepository.save(collecte);
    }

    // Update collection
    public Collecte updateCollecte(String id, Collecte updatedCollecte) {
        Collecte existing = getCollecteById(id);

        existing.setVilleId(updatedCollecte.getVilleId());
        existing.setNomVille(updatedCollecte.getNomVille());
        existing.setStatut(updatedCollecte.getStatut());

        return collecteRepository.save(existing);
    }

    // Delete collection
    public void deleteCollecte(String id) {
        if (!collecteRepository.existsById(id)) {
            throw new RuntimeException("Collecte not found: " + id);
        }

        collecteRepository.deleteById(id);
    }
}
