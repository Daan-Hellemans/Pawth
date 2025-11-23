package be.kdg.integration3.pawth.domain.route.generated;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class GeneratedRoute {

    private List<Point> firstHalf;
    private List<Point> secondHalf;

    private double distance;
    private double duration;

    public GeneratedRoute() {
        this.firstHalf = new ArrayList<>();
        this.secondHalf = new ArrayList<>();
    }

}