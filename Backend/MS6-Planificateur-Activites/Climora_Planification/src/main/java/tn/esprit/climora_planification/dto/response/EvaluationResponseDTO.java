package tn.esprit.climora_planification.dto.response;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDateTime;
import tn.esprit.climora_planification.domain.enume.Verdict;

@Getter
@Setter
public class EvaluationResponseDTO {
    private Long id;
    private Integer score;
    private Verdict verdict;
    private LocalDateTime dateEvaluation;
    private Long activiteId;
}