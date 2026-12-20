package tn.esprit.climora_planification.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import tn.esprit.climora_planification.dto.PrevisionJourResponse;

import java.time.LocalDate;


@FeignClient(name = "previsions-service")
    public interface PrevisionClient {

    @GetMapping("/api/previsions/villes/{villeId}/jours/{date}")
    PrevisionJourResponse getPrevisionJour(
            @PathVariable Long villeId,
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate date
    );
    }

