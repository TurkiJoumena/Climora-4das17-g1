
package tn.climora.meteo.service;

import tn.climora.meteo.entity.Collecte;
import tn.climora.meteo.exception.ResourceNotFoundException;
import tn.climora.meteo.repository.CollecteRepository;
import tn.climora.meteo.enums.StatutCollecte;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CollecteService {

    private final CollecteRepository collecteRepository;

    public CollecteService(CollecteRepository collecteRepository) {
        this.collecteRepository = collecteRepository;
    }

    public List<Collecte> getAllCollectes() {
        return collecteRepository.findAll();
    }

    public Collecte getCollecteById(String id) {
        return collecteRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Collection not found: " + id
                        )
                );
    }

    public List<Collecte> getCollectesByVille(String villeId) {
        return collecteRepository.findByVilleId(villeId);
    }

    public Collecte createCollecte(Collecte collecte) {
        collecte.setDateCollecte(LocalDateTime.now());
        collecte.setStatut(StatutCollecte.EN_ATTENTE);
        return collecteRepository.save(collecte);
    }

    public Collecte updateCollecte(String id, Collecte updatedCollecte) {
        Collecte existing = getCollecteById(id);

        existing.setVilleId(updatedCollecte.getVilleId());
        existing.setNomVille(updatedCollecte.getNomVille());
        existing.setStatut(updatedCollecte.getStatut());
        existing.setMesuresIds(updatedCollecte.getMesuresIds());

        return collecteRepository.save(existing);
    }

    public void deleteCollecte(String id) {
        if (!collecteRepository.existsById(id)) {
            throw new ResourceNotFoundException(
                    "Collection not found: " + id
            );
        }

        collecteRepository.deleteById(id);
    }
}
