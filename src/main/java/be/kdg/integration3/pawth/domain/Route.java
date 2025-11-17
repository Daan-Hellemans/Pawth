package be.kdg.integration3.pawth.domain;

import lombok.Data;

import java.util.ArrayList;
import java.util.List;

@Data
public class Route {

    private List<Point> firstHalf;
    private List<Point> secondHalf;

    private double distance;
    private double duration;

    public Route() {
        this.firstHalf = new ArrayList<>();
        this.secondHalf = new ArrayList<>();
    }

}