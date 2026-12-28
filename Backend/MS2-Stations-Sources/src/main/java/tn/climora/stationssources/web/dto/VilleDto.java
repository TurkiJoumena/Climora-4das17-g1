package tn.climora.stationssources.web.dto;

// ville telle que ms1 la renvoie, les noms des champs sont ceux de son json
public record VilleDto(Long id, String name, String country, Double latitude, Double longitude) {
}