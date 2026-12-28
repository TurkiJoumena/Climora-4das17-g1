package tn.climora.stationssources.web.dto;

import tn.climora.stationssources.domain.enums.ModeAcces;
import tn.climora.stationssources.domain.enums.TypeDonnees;

import java.time.LocalDateTime;

// evenement envoye quand la source active d'un type change (activation par l'admin ou bascule automatique)
public record SourceActiveChangedEvent(
        TypeDonnees typeDonnees,
        Long sourceId,
        String nom,
        String urlApi,
        ModeAcces modeAcces,
        Long ancienneSourceId,
        String ancienneSource,
        String raison,
        LocalDateTime date) {
}
