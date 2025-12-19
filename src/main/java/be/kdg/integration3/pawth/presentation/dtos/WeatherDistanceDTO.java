package be.kdg.integration3.pawth.presentation.dtos;

import java.sql.Date;
import java.time.LocalDate;

public class WeatherDistanceDTO {
    private LocalDate day;
    private Double totalDistanceKm;
    private Double temperatureC;
    private Double humidityPercent;

    public WeatherDistanceDTO(Date day,Double totalDistanceKm, Double temperatureC, Double humidityPercent) {
        this.day = day.toLocalDate();
        this.totalDistanceKm = totalDistanceKm;
        this.temperatureC = temperatureC;
        this.humidityPercent = humidityPercent;
    }

    public LocalDate getDay() {
        return day;
    }

    public void setDay(LocalDate day) {
        this.day = day;
    }

    public Double getTotalDistanceKm() {
        return totalDistanceKm;
    }

    public void setTotalDistanceKm(Double totalDistanceKm) {
        this.totalDistanceKm = totalDistanceKm;
    }

    public Double getTemperatureC() {
        return temperatureC;
    }

    public void setTemperatureC(Double temperatureC) {
        this.temperatureC = temperatureC;
    }

    public Double getHumidityPercent() {
        return humidityPercent;
    }

    public void setHumidityPercent(Double humidityPercent) {
        this.humidityPercent = humidityPercent;
    }

    @Override
    public String toString() {
        return "WeatherDistanceDTO{" +
                "day=" + day +
                ", totalDistanceKm=" + totalDistanceKm +
                ", temperatureC=" + temperatureC +
                ", humidityPercent=" + humidityPercent +
                '}';
    }
}
