package tn.climora.stationssources.web.dto;

import java.util.List;

// la ville recue de ms1 et les stations de ms2 autour d'elle
public record StationsVilleResponse(VilleDto ville, List<StationProcheResponse> stations) {
}