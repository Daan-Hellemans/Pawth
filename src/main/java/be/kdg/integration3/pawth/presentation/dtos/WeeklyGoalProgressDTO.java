package be.kdg.integration3.pawth.presentation.dtos;

public class WeeklyGoalProgressDTO {
    private int year;
    private int week;
    private double totalDistanceMeters;
    private int walks;
    private double totalMinutes;
    private String goalType;
    private double goal;

    public WeeklyGoalProgressDTO(Number year, Number week, Number totalDistanceMeters,
                                 Number walks, Number totalMinutes, String goalType, Number goal) {
        this.year = year.intValue();
        this.week = week.intValue();
        this.totalDistanceMeters = totalDistanceMeters.doubleValue();
        this.walks = walks.intValue();
        this.totalMinutes = totalMinutes.doubleValue();
        this.goalType = goalType.toString();
        this.goal = goal.doubleValue();
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getWeek() {
        return week;
    }

    public void setWeek(int week) {
        this.week = week;
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public void setTotalDistanceMeters(double totalDistanceMeters) {
        this.totalDistanceMeters = totalDistanceMeters;
    }

    public int getWalks() {
        return walks;
    }

    public void setWalks(int walks) {
        this.walks = walks;
    }

    public double getTotalMinutes() {
        return totalMinutes;
    }

    public void setTotalMinutes(double totalMinutes) {
        this.totalMinutes = totalMinutes;
    }

    public String getGoalType() {
        return goalType;
    }

    public void setGoalType(String goalType) {
        this.goalType = goalType;
    }

    public double getGoal() {
        return goal;
    }

    public void setGoal(double goal) {
        this.goal = goal;
    }
}
