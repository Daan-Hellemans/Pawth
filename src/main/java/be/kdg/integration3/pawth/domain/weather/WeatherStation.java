package be.kdg.integration3.pawth.domain.weather;

import be.kdg.integration3.pawth.domain.user.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vw_weather_station")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class WeatherStation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "device_uid", nullable = false, unique = true, length = 10)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String deviceUid;

    @Column(name = "activation_code", nullable = false, unique = true, length = 11)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String activationCode;

    @OneToOne
    @JoinColumn(name = "registered_user_id", unique = true)
    @JsonIgnore
    private User registeredUser;

    @Column
    private Double latitude;

    @Column
    private Double longitude;

    @Column(name = "registered_on", columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime registeredOn;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "weather_station_status_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private WeatherStationStatus status = WeatherStationStatus.OFFLINE;

    @OneToMany(mappedBy = "station", cascade = CascadeType.ALL)
    @JsonIgnore
    private List<WeatherRecord> records;

    @Transient
    public static final Double PRICE = 19.99;
}
