package tn.esprit.climora_planification.dto;

import tn.esprit.climora_planification.domain.enume.ConditionPrevue;

import java.time.LocalDate;

public record PrevisionJourResponse(
        LocalDate date,
        Double tempMin,
        Double tempMax,
        Integer probabilitePluie,
        ConditionPrevue condition
) {
}
