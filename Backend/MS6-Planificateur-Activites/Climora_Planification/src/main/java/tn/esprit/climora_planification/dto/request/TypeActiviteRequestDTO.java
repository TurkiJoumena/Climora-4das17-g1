package tn.esprit.climora_planification.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class TypeActiviteRequestDTO {

    @NotBlank(message = "Le nom est obligatoire")
    private String nom;

    @NotNull
    private Double tempMin;

    @NotNull
    private Double tempMax;

    @NotNull
    @PositiveOrZero
    private Integer probabilitePluieMax;
}