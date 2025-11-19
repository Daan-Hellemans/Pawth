package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "weather_stations")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class WeatherStation {
        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        @Column(name = "station_id")
        private Integer stationId;

        @Column(name = "device_uid", nullable = false, unique = true, columnDefinition = "CHAR(10)")
        private String deviceUid;

        @Column(name = "activation_code", nullable = false, unique = true, columnDefinition = "CHAR(11)")
        private String activationCode;

        @ManyToOne
        @JoinColumn(name = "registered_user_id")
        private User registeredUser;

        private Double latitude;
        private Double longitude;
    }

