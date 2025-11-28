package be.kdg.integration3.pawth.presentation.viewmodel;

import lombok.Data;

@Data
public class WeeklyProgressViewModel {

    @Data
    public static class Goal {
        private long target;
        private long achieved;
    }

    private final Goal distance = new Goal();
    private final Goal times = new Goal();
    private final Goal duration = new Goal();

    public boolean hasDistance() {
        return distance.target > 0;
    }

    public boolean hasTimes() {
        return times.target > 0;
    }
    public boolean hasDuration() {
        return duration.target > 0;
    }

    public double getDistancePercent() {
        return computePercent(distance.achieved, distance.target);
    }

    public double getTimesPercent() {
        return computePercent(times.achieved, times.target);
    }

    public double getDurationPercent() {
        return computePercent(duration.achieved, duration.target);
    }

    private double computePercent(long achieved, long target) {
        if (target <= 0) return 0.0;
        double p = (double) achieved * 100.0 / (double) target;
        return Math.round(p * 100.0) / 100.0;
    }

}