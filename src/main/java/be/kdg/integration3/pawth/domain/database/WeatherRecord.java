package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "weather_record")
@Data
public class WeatherRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "temperature")
    private double temperatureCelsius;

    @Column(name = "humidity")
    private int humidityPercent;

    @Column(name = "pressure")
    private double pressureHPa;

    @Column(name = "air_quality")
    private int aqIndex;

    @Column(name = "uv_index")
    private double uvIndex;

    @Column(name = "measured_at")
    private LocalDateTime timestamp;

    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private WeatherStation station;

}
