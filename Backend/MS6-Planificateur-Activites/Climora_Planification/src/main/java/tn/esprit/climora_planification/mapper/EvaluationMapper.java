package tn.esprit.climora_planification.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.climora_planification.domain.entities.Evaluation;
import tn.esprit.climora_planification.dto.response.EvaluationResponseDTO;

@Component
public class EvaluationMapper {

    public EvaluationResponseDTO toResponseDTO(Evaluation evaluation) {
        EvaluationResponseDTO dto = new EvaluationResponseDTO();
        dto.setId(evaluation.getId());
        dto.setScore(evaluation.getScore());
        dto.setVerdict(evaluation.getVerdict());
        dto.setDateEvaluation(evaluation.getDateEvaluation());

        if (evaluation.getActivite() != null) {
            dto.setActiviteId(evaluation.getActivite().getId());
        }

        return dto;
    }
}