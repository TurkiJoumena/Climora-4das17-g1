package tn.climora.stationssources.service;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import tn.climora.stationssources.domain.SourceDonnees;
import tn.climora.stationssources.domain.VerificationSource;
import tn.climora.stationssources.domain.enums.StatutSource;
import tn.climora.stationssources.domain.enums.TypeDonnees;
import tn.climora.stationssources.exception.BusinessRuleException;
import tn.climora.stationssources.exception.ResourceNotFoundException;
import tn.climora.stationssources.producer.SourceActiveProducer;
import tn.climora.stationssources.repository.ISourceDonneesRepository;
import tn.climora.stationssources.repository.IVerificationSourceRepository;
import tn.climora.stationssources.web.dto.SourceActiveChangedEvent;
import tn.climora.stationssources.web.dto.SourceRequest;
import tn.climora.stationssources.web.dto.SourceUpdateRequest;

import java.net.URI;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SourceDonneesServiceImpl implements ISourceDonneesService {

    // une source passe en DEGRADEE apres 3 echecs de suite
    private static final int ECHECS_AVANT_DEGRADATION = 3;

    private final ISourceDonneesRepository sourceRepository;
    private final IVerificationSourceRepository verificationRepository;
    private final SourceActiveProducer sourceActiveProducer;

    // client http de la supervision : chaque url de test a 5 secondes pour repondre
    private final RestClient client = RestClient.builder()
            .requestFactory(fabriqueAvecDelais())
            .build();

    @Override
    public List<SourceDonnees> findAll() {
        return sourceRepository.findAll();
    }

    @Override
    public SourceDonnees findById(Long id) {
        return sourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Source", id));
    }

    @Override
    public SourceDonnees findActive(TypeDonnees typeDonnees) {
        return sourceRepository.findByTypeDonneesAndStatut(typeDonnees, StatutSource.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException("Aucune source active pour le type " + typeDonnees));
    }

    @Override
    public SourceDonnees create(SourceRequest request) {
        if (sourceRepository.existsByNomIgnoreCase(request.nom())) {
            throw new BusinessRuleException("Une source nommee " + request.nom() + " existe deja");
        }
        SourceDonnees source = new SourceDonnees();
        source.setNom(request.nom());
        source.setUrlApi(request.urlApi());
        source.setUrlTest(request.urlTest());
        source.setTypeDonnees(request.typeDonnees());
        source.setModeAcces(request.modeAcces());
        source.setPriorite(request.priorite());
        // une nouvelle source est de secours tant que l'admin ne l'active pas
        source.setStatut(StatutSource.DISPONIBLE);
        return sourceRepository.save(source);
    }

    @Override
    public SourceDonnees update(Long id, SourceUpdateRequest request) {
        SourceDonnees source = findById(id);
        source.setNom(request.nom());
        source.setUrlApi(request.urlApi());
        source.setUrlTest(request.urlTest());
        source.setPriorite(request.priorite());
        if (request.statut() != null) {
            changerStatut(source, request.statut());
        }
        return sourceRepository.save(source);
    }

    // le statut ACTIVE ne passe que par activer(), pour garder une seule source active par type
    private void changerStatut(SourceDonnees source, StatutSource nouveau) {
        if (nouveau == StatutSource.ACTIVE) {
            throw new BusinessRuleException("Utiliser PATCH /api/sources/{id}/activation pour activer une source");
        }
        if (source.estActive() && nouveau == StatutSource.DESACTIVEE) {
            throw new BusinessRuleException("Activer une autre source avant de desactiver la source active");
        }
        source.setStatut(nouveau);
    }

    @Override
    @Transactional
    public SourceDonnees activer(Long id) {
        SourceDonnees source = findById(id);
        if (source.getStatut() == StatutSource.DESACTIVEE) {
            throw new BusinessRuleException("Une source desactivee ne peut pas etre activee");
        }
        if (source.estActive()) {
            return source;
        }
        SourceDonnees ancienne = sourceRepository
                .findByTypeDonneesAndStatut(source.getTypeDonnees(), StatutSource.ACTIVE)
                .orElse(null);
        if (ancienne != null) {
            ancienne.setStatut(StatutSource.DISPONIBLE);
            sourceRepository.save(ancienne);
        }
        source.activer();
        SourceDonnees activee = sourceRepository.save(source);
        prevenirChangement(activee, ancienne, "ACTIVATION_ADMIN");
        return activee;
    }

    @Override
    public List<VerificationSource> findVerifications(Long sourceId) {
        findById(sourceId);
        return verificationRepository.findTop50BySourceIdOrderByDateVerificationDesc(sourceId);
    }

    // appel synchrone de l'url de test, utilise par la supervision et par l'admin
    @Override
    @Transactional
    public VerificationSource verifier(Long id) {
        SourceDonnees source = findById(id);
        if (source.getStatut() == StatutSource.DESACTIVEE) {
            throw new BusinessRuleException("Une source desactivee n'est pas verifiee");
        }

        long debut = System.currentTimeMillis();
        boolean disponible = repond(source.getUrlTest());
        int duree = (int) (System.currentTimeMillis() - debut);

        VerificationSource verification = new VerificationSource();
        verification.setDateVerification(LocalDateTime.now());
        verification.setDisponible(disponible);
        verification.setTempsReponseMs(duree);
        verification.setSource(source);
        verificationRepository.save(verification);
        System.out.println("Verification de " + source.getNom() + " : "
                + (disponible ? "disponible" : "indisponible") + " (" + duree + " ms)");

        if (disponible && source.getStatut() == StatutSource.DEGRADEE) {
            // elle repond de nouveau : elle redevient une source de secours
            source.setStatut(StatutSource.DISPONIBLE);
            sourceRepository.save(source);
        } else if (!disponible && echecsDeSuite(source.getId())) {
            degrader(source);
        }
        return verification;
    }

    private boolean repond(String url) {
        if (url == null || url.isBlank()) {
            return false;
        }
        try {
            ResponseEntity<Void> reponse = client.get().uri(URI.create(url)).retrieve().toBodilessEntity();
            return reponse.getStatusCode().is2xxSuccessful();
        } catch (RestClientException | IllegalArgumentException e) {
            return false;
        }
    }

    private boolean echecsDeSuite(Long sourceId) {
        List<VerificationSource> dernieres = verificationRepository.findTop3BySourceIdOrderByIdDesc(sourceId);
        return dernieres.size() == ECHECS_AVANT_DEGRADATION
                && dernieres.stream().noneMatch(v -> Boolean.TRUE.equals(v.getDisponible()));
    }

    // si la source en panne etait active, la source de secours du meme type la remplace (priorite la plus petite)
    private void degrader(SourceDonnees source) {
        if (source.getStatut() == StatutSource.DEGRADEE) {
            return;
        }
        if (source.estActive()) {
            List<SourceDonnees> secours = sourceRepository
                    .findByTypeDonneesAndStatutOrderByPrioriteAsc(source.getTypeDonnees(), StatutSource.DISPONIBLE);
            if (secours.isEmpty()) {
                // sans secours on la garde active, sinon ms3 et ms5 n'auraient plus aucune source
                System.out.println("Aucune source de secours " + source.getTypeDonnees() + ", "
                        + source.getNom() + " reste active");
                return;
            }
            SourceDonnees remplacante = secours.get(0);
            source.marquerDegradee();
            sourceRepository.save(source);
            remplacante.activer();
            sourceRepository.save(remplacante);
            System.out.println("Bascule automatique " + source.getTypeDonnees() + " : "
                    + source.getNom() + " -> " + remplacante.getNom());
            prevenirChangement(remplacante, source, "BASCULE_AUTOMATIQUE");
            return;
        }
        source.marquerDegradee();
        sourceRepository.save(source);
    }

    // ms3 ou ms5 apprend tout de suite quelle source utiliser, sans attendre son prochain appel
    private void prevenirChangement(SourceDonnees nouvelle, SourceDonnees ancienne, String raison) {
        sourceActiveProducer.publierChangement(new SourceActiveChangedEvent(
                nouvelle.getTypeDonnees(),
                nouvelle.getId(),
                nouvelle.getNom(),
                nouvelle.getUrlApi(),
                nouvelle.getModeAcces(),
                ancienne != null ? ancienne.getId() : null,
                ancienne != null ? ancienne.getNom() : null,
                raison,
                LocalDateTime.now()));
    }

    private static SimpleClientHttpRequestFactory fabriqueAvecDelais() {
        SimpleClientHttpRequestFactory fabrique = new SimpleClientHttpRequestFactory();
        fabrique.setConnectTimeout(Duration.ofSeconds(5));
        fabrique.setReadTimeout(Duration.ofSeconds(5));
        return fabrique;
    }
}
