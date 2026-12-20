package tn.climora.stationssources.scheduler;

import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import tn.climora.stationssources.domain.SourceDonnees;
import tn.climora.stationssources.domain.enums.StatutSource;
import tn.climora.stationssources.service.ISourceDonneesService;

// supervision : a intervalle regulier, ms2 verifie toutes les sources sauf les desactivees
@Component
@RequiredArgsConstructor
public class SupervisionSources {

    private final ISourceDonneesService sourceService;

    @Scheduled(initialDelayString = "${supervision.delai-initial-ms}", fixedDelayString = "${supervision.delai-ms}")
    public void verifierSources() {
        for (SourceDonnees source : sourceService.findAll()) {
            if (source.getStatut() == StatutSource.DESACTIVEE) {
                continue;
            }
            try {
                sourceService.verifier(source.getId());
            } catch (RuntimeException e) {
                System.out.println("Verification impossible pour " + source.getNom() + " : " + e.getMessage());
            }
        }
    }
}
