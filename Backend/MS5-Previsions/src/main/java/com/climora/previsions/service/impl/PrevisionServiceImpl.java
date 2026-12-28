package com.climora.previsions.service.impl;

import com.climora.previsions.client.LocalisationClient;
import com.climora.previsions.client.MeteoApiClient;
import com.climora.previsions.client.dto.SourceDto;
import com.climora.previsions.client.dto.VilleDto;
import com.climora.previsions.domain.entity.Prevision;
import com.climora.previsions.domain.entity.PrevisionJour;
import com.climora.previsions.exception.ResourceNotFoundException;
import com.climora.previsions.producer.ForecastProducer;
import com.climora.previsions.repository.PrevisionRepository;
import com.climora.previsions.service.IPrevisionService;
import com.climora.previsions.service.SourceActiveService;
import com.climora.previsions.web.dto.PrevisionJourResponse;
import com.climora.previsions.web.dto.PrevisionResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
public class PrevisionServiceImpl implements IPrevisionService {

    private static final Logger log = LoggerFactory.getLogger(PrevisionServiceImpl.class);

    private final PrevisionRepository previsionRepository;
    private final ForecastProducer forecastProducer;
    private final LocalisationClient localisationClient;
    private final SourceActiveService sourceActiveService;
    private final MeteoApiClient meteoApiClient;
    private final TransactionTemplate transactionTemplate;

    public PrevisionServiceImpl(PrevisionRepository previsionRepository,
                                ForecastProducer forecastProducer,
                                LocalisationClient localisationClient,
                                SourceActiveService sourceActiveService,
                                MeteoApiClient meteoApiClient,
                                PlatformTransactionManager transactionManager) {
        this.previsionRepository = previsionRepository;
        this.forecastProducer = forecastProducer;
        this.localisationClient = localisationClient;
        this.sourceActiveService = sourceActiveService;
        this.meteoApiClient = meteoApiClient;
        this.transactionTemplate = new TransactionTemplate(transactionManager);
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
    public void actualiser(Long villeId) {
        SourceDto source = sourceActiveService.getSourceActive();   // 1. MS2

        if (villeId != null) {
            actualiserVille(villeId, source);
            return;
        }
        List<Long> villes = previsionRepository.findAllVilleIds();
        int echecs = 0;
        for (Long id : villes) {
            try {
                actualiserVille(id, source);
            } catch (RuntimeException e) {
                echecs++;
                log.warn("Actualisation impossible pour la ville {} : {}", id, e.getMessage());
            }
        }
        log.info("Actualisation terminée : {} ville(s), {} échec(s)", villes.size(), echecs);
    }

    private void actualiserVille(Long villeId, SourceDto source) {
        VilleDto ville = localisationClient.getVille(villeId);                         // 2. MS1 (Feign)
        List<PrevisionJour> jours = meteoApiClient.recupererPrevisions(source, ville); // 3. API météo

        LocalDateTime dateGeneration = LocalDateTime.now();
        Prevision saved = transactionTemplate.execute(status -> {                      // 4. PostgreSQL
            Prevision prevision = previsionRepository.findByVilleId(villeId)
                .orElseGet(() -> new Prevision(villeId, source.id()));
            prevision.setSourceId(source.id());
            prevision.setDateGeneration(dateGeneration);
            prevision.remplacerJours(jours);
            return previsionRepository.save(prevision);
        });

        Double temperatureMax = jours.stream()
            .map(PrevisionJour::getTempMax)
            .filter(Objects::nonNull)
            .max(Double::compare)
            .orElse(null);
        forecastProducer.envoyerForecastUpdated(saved.getVilleId(), temperatureMax); // 5. RabbitMQ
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
            .orElseThrow(() -> new ResourceNotFoundException("Aucune prévision pour la ville " + villeId));
    }
}
