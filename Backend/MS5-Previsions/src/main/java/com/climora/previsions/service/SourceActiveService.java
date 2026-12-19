package com.climora.previsions.service;

import com.climora.previsions.client.SourcesClient;
import com.climora.previsions.client.dto.SourceDto;
import com.climora.previsions.exception.ServiceUnavailableException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;

@Service
public class SourceActiveService {

    static final String TYPE_PREVISION = "PREVISION";
    private static final Logger log = LoggerFactory.getLogger(SourceActiveService.class);

    private final SourcesClient sourcesClient;
    private volatile SourceDto sourceCourante;

    public SourceActiveService(SourcesClient sourcesClient) {
        this.sourcesClient = sourcesClient;
    }

    @EventListener(ApplicationReadyEvent.class)
    public void chargerAuDemarrage() {
        try {
            rafraichir();
        } catch (RuntimeException e) {
            log.warn("Source active non chargée au démarrage (MS2 indisponible ?) : {}", e.getMessage());
        }
    }

    public SourceDto getSourceActive() {
        SourceDto source = sourceCourante;
        return source != null ? source : rafraichir();
    }

    public synchronized SourceDto rafraichir() {
        try {
            SourceDto source = sourcesClient.getSourceActive(TYPE_PREVISION);
            if (source == null || source.urlApi() == null) {
                throw new IllegalStateException("MS2 n'a renvoyé aucune source de prévisions exploitable");
            }
            sourceCourante = source;
            log.info("Source de prévisions active : id={}, nom={}", source.id(), source.nom());
            return source;
        } catch (RuntimeException e) {
            if (sourceCourante != null) {
                log.warn("MS2 indisponible ({}), on garde la dernière source connue : id={}",
                    e.getMessage(), sourceCourante.id());
                return sourceCourante;
            }
            throw new ServiceUnavailableException(
                "Aucune source de prévisions connue et MS2 est indisponible", e);
        }
    }
}
