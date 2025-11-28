package be.kdg.integration3.pawth.domain.dtos;

import java.sql.Date;
import java.time.LocalDate;

public class DailyDistanceDto {
    private Long userId;
    private LocalDate date;
    private double totalDistanceMeters;

    public DailyDistanceDto(Long userId, Date date, double totalDistanceMeters) {
        this.userId = userId;
        this.date = date.toLocalDate();
        this.totalDistanceMeters = totalDistanceMeters;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public double getTotalDistanceMeters() {
        return totalDistanceMeters;
    }

    public void setTotalDistanceMeters(double totalDistanceMeters) {
        this.totalDistanceMeters = totalDistanceMeters;
    }
}

