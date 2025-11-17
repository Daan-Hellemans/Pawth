package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.Weather;
import be.kdg.integration3.pawth.domain.database.WeatherStation;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface WeatherRepository extends JpaRepository<Weather, Long> {

    @NonNull
    List<Weather> findAll();

    void deleteById(@NonNull Long id);

    @NonNull
    Optional<Weather> findTopByStationOrderByTimestampDesc(WeatherStation station);
}