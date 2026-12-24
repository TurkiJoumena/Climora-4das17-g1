package tn.esprit.climora_planification.mapper;

import org.springframework.stereotype.Component;
import tn.esprit.climora_planification.domain.entities.TypeActivite;
import tn.esprit.climora_planification.dto.request.TypeActiviteRequestDTO;
import tn.esprit.climora_planification.dto.response.TypeActiviteResponseDTO;

@Component
public class TypeActiviteMapper {

    public TypeActivite toEntity(TypeActiviteRequestDTO dto) {
        TypeActivite type = new TypeActivite();
        type.setNom(dto.getNom());
        type.setTempMin(dto.getTempMin());
        type.setTempMax(dto.getTempMax());
        type.setProbabilitePluieMax(dto.getProbabilitePluieMax());
        return type;
    }

    public TypeActiviteResponseDTO toResponseDTO(TypeActivite type) {
        TypeActiviteResponseDTO dto = new TypeActiviteResponseDTO();
        dto.setId(type.getId());
        dto.setNom(type.getNom());
        dto.setTempMin(type.getTempMin());
        dto.setTempMax(type.getTempMax());
        dto.setProbabilitePluieMax(type.getProbabilitePluieMax());
        return dto;
    }
}