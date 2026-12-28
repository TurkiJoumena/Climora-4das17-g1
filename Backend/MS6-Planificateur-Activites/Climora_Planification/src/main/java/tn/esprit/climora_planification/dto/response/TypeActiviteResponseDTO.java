package tn.esprit.climora_planification.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TypeActiviteResponseDTO {

    private Long id;
    private String nom;
    private Double tempMin;
    private Double tempMax;
    private Integer probabilitePluieMax;
}