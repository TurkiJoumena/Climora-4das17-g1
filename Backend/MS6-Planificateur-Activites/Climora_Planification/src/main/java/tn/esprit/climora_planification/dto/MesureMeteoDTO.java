package tn.esprit.climora_planification.dto;


import java.time.LocalDateTime;

public record MesureMeteoDTO(
        String id,
        String collecteId,
        String villeId,
        String nomVille,
        double temperature,
        double humidite,
        double vitesseVent,
        double pression,
        String condition,
        LocalDateTime dateMesure
) {}