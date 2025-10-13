package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.Weather;
import be.kdg.integration3.pawth.domain.WeatherStation;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface WeatherRepository extends JpaRepository<Weather, Long> {

    @NonNull
    List<Weather> findAll();

    void deleteById(@NonNull Long id);

    @NonNull
    Optional<Weather> findTopByStationOrderByTimestampDesc(WeatherStation station);
}