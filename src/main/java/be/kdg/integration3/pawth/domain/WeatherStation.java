package be.kdg.integration3.pawth.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "weather_stations")
public class WeatherStation {
    @Id
    private Long id;

    @Column(name = "mac_address")
    private String mac;

    private double latitude;
    private double longitude;
    private String description;
}