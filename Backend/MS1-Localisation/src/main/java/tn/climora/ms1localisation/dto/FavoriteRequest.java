package tn.climora.ms1localisation.dto;

import jakarta.validation.constraints.NotNull;

public record FavoriteRequest(

        @NotNull(message = "City ID obligatoire")
        Long cityId

) {}