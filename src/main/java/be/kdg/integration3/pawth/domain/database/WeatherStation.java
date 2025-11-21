package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.WeatherStationStatus;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name = "weather_stations")
public class WeatherStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "device_uid", nullable = false, unique = true, columnDefinition = "CHAR(10)")
    private String deviceUid;

    @Column(name = "activation_code", nullable = false, unique = true, columnDefinition = "CHAR(11)")
    private String activationCode;

    @OneToOne
    @JoinColumn(name = "registered_user_id", unique = true)
    private User registeredUser;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WeatherStationStatus status = WeatherStationStatus.OFFLINE;

    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL)
    private List<WeatherRecord> records;

}
