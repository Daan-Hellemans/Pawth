package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;

@Entity
@Table(name = "weather_stations")
public class WeatherStation {

    @Id
    private Integer id;

    @Column(name = "mac_address")
    private String mac;

    @Column
    private double latitude;

    @Column
    private double longitude;

    @OneToOne
    @JoinColumn(name = "station_id")
    private WeatherStation weatherStation;
}