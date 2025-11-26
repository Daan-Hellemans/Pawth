package be.kdg.integration3.pawth.domain;

import java.util.List;

public class DailyDistanceGoalDto {
    private List<WeeklyGoalProgressDto> dailyDistances;
    private String goalType;
    private double goal;

    public DailyDistanceGoalDto(List<WeeklyGoalProgressDto> dailyDistances,String goalType, Double goal) {
        this.dailyDistances = dailyDistances;
        this.goalType = goalType;
        this.goal = goal;
    }

    public List<WeeklyGoalProgressDto> getDailyDistances() {
        return dailyDistances;
    }

    public void setDailyDistances(List<WeeklyGoalProgressDto> dailyDistances) {
        this.dailyDistances = dailyDistances;
    }

    public double getGoal() {
        return goal;
    }

    public void setGoal(double goal) {
        this.goal = goal;
    }
}
