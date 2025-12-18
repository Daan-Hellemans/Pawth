package be.kdg.integration3.pawth.presentation.viewmodel.route;

public class StepViewModel {
    private Double distance;
    private String type;
    private Boolean isLit;
    private Double latitude;
    private Double longitude;

    public Double getDistance() {
        return distance;
    }

    public void setDistance(Double distance) {
        this.distance = distance;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public Boolean getIsLit() {
        return isLit;
    }

    public void setIsLit(Boolean lit) {
        isLit = lit;
    }

    public Double getLatitude() {
        return latitude;
    }

    public void setLatitude(Double latitude) {
        this.latitude = latitude;
    }

    public Double getLongitude() {
        return longitude;
    }

    public void setLongitude(Double longitude) {
        this.longitude = longitude;
    }
}
