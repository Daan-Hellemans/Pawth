package be.kdg.integration3.pawth.domain;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "weather_readings")
@Data
public class Weather {
    @Id
    private Long id;

    @Column(name = "temperature")
    private double temperatureCelsius;

    @Column(name = "humidity")
    private double humidityPercent;

    @Column(name = "pressure")
    private double pressureHPa;

    @Column(name = "gas_resistance")
    private double aqIndex;

    private double uvIndex;
    private LocalDateTime timestamp;
    private double altitude;

    @ManyToOne
    private WeatherStation station;

}
