package be.kdg.integration3.pawth.domain.dtos;

public class WeekDistanceComparisonDto {
    private int week;
    private double parkDistance;
    private double streetDistance;

    public WeekDistanceComparisonDto(Number week, double parkDistance, double streetDistance) {
        this.week = week.intValue();
        this.parkDistance = parkDistance;
        this.streetDistance = streetDistance;
    }

    public double getParkDistance() {
        return parkDistance;
    }

    public void setParkDistance(double parkDistance) {
        this.parkDistance = parkDistance;
    }

    public int getWeek() {
        return week;
    }

    public void setWeek(int week) {
        this.week = week;
    }

    public double getStreetDistance() {
        return streetDistance;
    }

    public void setStreetDistance(double streetDistance) {
        this.streetDistance = streetDistance;
    }
}
