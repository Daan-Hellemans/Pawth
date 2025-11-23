package be.kdg.integration3.pawth.domain.route.generated;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class Point {

    private double latitude;
    private double longitude;

    private String instruction;

    private double duration;
    private double distance;

    public Point(double latitude, double longitude) {
        this.latitude = latitude;
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return String.format("(%f, %f) %s in %.2fm (~%.1fs)", latitude, longitude, instruction, distance, duration);
    }

}