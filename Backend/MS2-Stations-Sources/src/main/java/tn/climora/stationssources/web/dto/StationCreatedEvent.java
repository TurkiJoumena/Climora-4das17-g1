package tn.climora.stationssources.web.dto;

// evenement envoye a ms1 a chaque station creee
public record StationCreatedEvent(Long stationId, Double latitude, Double longitude) {
}
