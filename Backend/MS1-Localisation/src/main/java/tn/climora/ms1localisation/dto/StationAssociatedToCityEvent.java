
package tn.climora.ms1localisation.dto;

public class StationAssociatedToCityEvent {

    private Long stationId;
    private Long cityId;
    private String cityName;
    private String country;
    private Double distanceKm;

    public StationAssociatedToCityEvent() {
    }

    public StationAssociatedToCityEvent(
            Long stationId,
            Long cityId,
            String cityName,
            String country,
            Double distanceKm) {

        this.stationId = stationId;
        this.cityId = cityId;
        this.cityName = cityName;
        this.country = country;
        this.distanceKm = distanceKm;
    }

    public Long getStationId() {
        return stationId;
    }

    public Long getCityId() {
        return cityId;
    }

    public String getCityName() {
        return cityName;
    }

    public String getCountry() {
        return country;
    }

    public Double getDistanceKm() {
        return distanceKm;
    }
}
