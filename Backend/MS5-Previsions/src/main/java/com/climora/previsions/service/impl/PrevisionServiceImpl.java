package com.climora.previsions.service.impl;

import com.climora.previsions.domain.entity.Prevision;
import com.climora.previsions.domain.entity.PrevisionJour;
import com.climora.previsions.exception.ResourceNotFoundException;
import com.climora.previsions.producer.ForecastProducer;
import com.climora.previsions.repository.PrevisionRepository;
import com.climora.previsions.service.IPrevisionService;
import com.climora.previsions.web.dto.PrevisionJourResponse;
import com.climora.previsions.web.dto.PrevisionResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Service
public class PrevisionServiceImpl implements IPrevisionService {

    private final PrevisionRepository previsionRepository;
    private final ForecastProducer forecastProducer;

    public PrevisionServiceImpl(PrevisionRepository previsionRepository,
                                ForecastProducer forecastProducer) {
        this.previsionRepository = previsionRepository;
        this.forecastProducer = forecastProducer;
    }

    @Override
    @Transactional(readOnly = true)
    public PrevisionResponse getPrevisionsVille(Long villeId) {
        return PrevisionResponse.from(trouverPrevision(villeId));
    }

    @Override
    @Transactional(readOnly = true)
    public PrevisionJourResponse getJour(Long villeId, LocalDate date) {
        PrevisionJour jour = trouverPrevision(villeId).trouverJour(date);
        if (jour == null) {
            throw new ResourceNotFoundException("Aucune prévision pour le " + date);
        }
        return PrevisionJourResponse.from(jour);
    }

    @Override
    @Transactional
    public void actualiser() {
        // Version provisoire : plus tard, appel à MS1, MS2 et à l'API météo.
        for (Prevision p : previsionRepository.findAll()) {
            // 1. Mise à jour et sauvegarde en PostgreSQL
            p.setDateGeneration(LocalDateTime.now());
            Prevision saved = previsionRepository.save(p);

            // 2. Publication dans RabbitMQ
            forecastProducer.envoyerForecastUpdated(saved.getVilleId(), saved.getDateGeneration());
        }
    }

    @Override
    @Transactional
    public void supprimer(Long id) {
        if (!previsionRepository.existsById(id)) {
            throw new ResourceNotFoundException("Prévision " + id + " introuvable");
        }
        previsionRepository.deleteById(id);
    }

    private Prevision trouverPrevision(Long villeId) {
        return previsionRepository.findByVilleId(villeId)
            .orElseThrow(() -> new ResourceNotFoundException(
                "Aucune prévision pour la ville " + villeId));
    }
}
