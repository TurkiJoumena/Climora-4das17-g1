package tn.esprit.climora_planification.mapper;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import tn.esprit.climora_planification.domain.entities.ActivitePlanifiee;
import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.dto.request.ActiviteRequestDTO;
import tn.esprit.climora_planification.dto.response.ActiviteResponseDTO;

import java.util.ArrayList;

@Component
@RequiredArgsConstructor
public class ActiviteMapper {

    private final EvaluationMapper evaluationMapper;

    public ActivitePlanifiee toEntity(ActiviteRequestDTO dto) {
        ActivitePlanifiee activity = new ActivitePlanifiee();

        activity.setVilleId(dto.getVilleId());
        activity.setDate(dto.getDate());

        TypeActivite type = new TypeActivite();
        type.setId(dto.getTypeActiviteId());

        activity.setTypeActivite(type);

        return activity;
    }

    public ActiviteResponseDTO toResponseDTO(ActivitePlanifiee activity) {
        ActiviteResponseDTO dto = new ActiviteResponseDTO();

        dto.setId(activity.getId());
        dto.setVilleId(activity.getVilleId());
        dto.setDate(activity.getDate());
        dto.setStatut(activity.getStatut());

        if (activity.getTypeActivite() != null) {
            dto.setTypeActiviteId(activity.getTypeActivite().getId());
            dto.setTypeActiviteNom(activity.getTypeActivite().getNom());
        }

        if (activity.getEvaluations() != null) {
            dto.setEvaluations(
                    activity.getEvaluations().stream()
                            .map(evaluationMapper::toResponseDTO)
                            .toList()
            );
        } else {
            dto.setEvaluations(new ArrayList<>());
        }

        return dto;
    }
}