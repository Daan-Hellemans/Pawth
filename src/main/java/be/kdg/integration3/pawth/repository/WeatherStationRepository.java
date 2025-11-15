package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.WeatherStation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface WeatherStationRepository extends JpaRepository<WeatherStation, Long> {
    Optional<WeatherStation> findByMac(String mac);
    //TODO Optional<WeatherStation> findByUid(String uid);
}
