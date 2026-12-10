
package tn.climora.stationssources.web.dto;

public class StationCreatedEvent {

    private Long stationId;
    private Double latitude;
    private Double longitude;

    public StationCreatedEvent() {
    }

    public StationCreatedEvent(
            Long stationId,
            Double latitude,
            Double longitude) {
        this.stationId = stationId;
        this.latitude = latitude;
        this.longitude = longitude;
    }

    public Long getStationId() {
        return stationId;
    }

    public Double getLatitude() {
        return latitude;
    }

    public Double getLongitude() {
        return longitude;
    }
}
