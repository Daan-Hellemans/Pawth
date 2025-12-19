package be.kdg.integration3.pawth.repository.weather;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface WeatherStationRepository extends JpaRepository<WeatherStation, Long> {

    Optional<WeatherStation> findByDeviceUid(String deviceUid);

    Optional<WeatherStation> findByRegisteredUser(User user);

    Optional<WeatherStation> findByActivationCode(String activationCode);

    @Query(value = """
            SELECT *
            FROM vw_weather_station ws
            WHERE ws.status = 'RUNNING'
            ORDER BY (
                6371 * acos(
                    cos(radians(:lat)) *
                    cos(radians(ws.latitude)) *
                    cos(radians(ws.longitude) - radians(:lon)) +
                    sin(radians(:lat)) *
                    sin(radians(ws.latitude))
                )
            )
            LIMIT 1
            """, nativeQuery = true)
    Optional<WeatherStation> findClosestRunningStation(@Param("lat") double latitude, @Param("lon") double longitude);

}