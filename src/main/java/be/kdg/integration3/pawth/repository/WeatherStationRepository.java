package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.WeatherStation;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WeatherStationRepository extends JpaRepository<WeatherStation, Long> {
    Optional<WeatherStation> findByMac(String mac);
}
