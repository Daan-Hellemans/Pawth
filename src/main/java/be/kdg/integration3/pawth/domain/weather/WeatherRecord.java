package be.kdg.integration3.pawth.domain.weather;

import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDateTime;

@Entity
@Immutable
@Table(name = "vw_weather_record")
@Data
public class WeatherRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "temperature", nullable = false)
    private double temperatureCelsius;

    @Column(name = "humidity", nullable = false)
    private int humidityPercent;

    @Column(name = "pressure", nullable = false)
    private double pressureHPa;

    @Column(name = "air_quality", nullable = false)
    private int aqIndex;

    @Column(name = "uv_index", nullable = false)
    private double uvIndex;

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME)
    @Column(name = "measured_at", nullable = false, columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime timestamp = LocalDateTime.now();

    @ManyToOne
    @JoinColumn(name = "station_id", nullable = false)
    private WeatherStation station;

    @JsonProperty("aqLabel")
    public String getAqLabel() {
        AirQuality airQuality = AirQuality.of(this.aqIndex);
        return airQuality != null
            ? airQuality.name().replace("_", " ").toLowerCase()
            : "unknown";
    }

}
