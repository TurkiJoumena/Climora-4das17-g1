package com.climora.previsions.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PrevisionScheduler {

    private static final Logger log = LoggerFactory.getLogger(PrevisionScheduler.class);
    private final IPrevisionService previsionService;

    public PrevisionScheduler(IPrevisionService previsionService) {
        this.previsionService = previsionService;
    }

    @Scheduled(cron = "${climora.previsions.refresh-cron:0 0 */6 * * *}")
    public void actualiserPeriodiquement() {
        try {
            previsionService.actualiser(null);
        } catch (RuntimeException e) {
            log.warn("Actualisation périodique impossible : {}", e.getMessage());
        }
    }
}
