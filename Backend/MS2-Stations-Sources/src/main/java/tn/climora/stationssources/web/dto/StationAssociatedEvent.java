package tn.climora.stationssources.web.dto;

// reponse de ms1 : la ville la plus proche de la station
public record StationAssociatedEvent(Long stationId, Long cityId, String cityName, String country, Double distanceKm) {
}
