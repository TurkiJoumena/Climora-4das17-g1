package tn.esprit.climora_planification.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;
import java.util.List;
import tn.esprit.climora_planification.domain.enume.StatutActivite;

@Getter
@Setter
public class ActiviteResponseDTO {

    private Long id;
    private Long villeId;
    private LocalDate date;
    private StatutActivite statut;

    private Long typeActiviteId;
    private String typeActiviteNom;

    private List<EvaluationResponseDTO> evaluations;
}