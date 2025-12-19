package be.kdg.integration3.pawth.repository.weather;

import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import lombok.NonNull;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface WeatherRepository extends JpaRepository<WeatherRecord, Long> {

    @NonNull
    List<WeatherRecord> findAll();

    void deleteById(@NonNull Long id);

    @NonNull
    Optional<WeatherRecord> findTopByStationOrderByTimestampDesc(WeatherStation station);
}