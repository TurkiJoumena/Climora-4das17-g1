package tn.esprit.climora_planification.dto.request;

import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class ActiviteRequestDTO {

    private Long villeId;
    private LocalDate date;
    private Long typeActiviteId;
}