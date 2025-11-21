package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.WeatherRecord;
import be.kdg.integration3.pawth.domain.database.WeatherStation;
import be.kdg.integration3.pawth.repository.WeatherRepository;
import be.kdg.integration3.pawth.repository.WeatherStationRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class WeatherServiceImpl implements WeatherService {
    private final WeatherRepository weatherRepository;
    private final WeatherStationRepository weatherStationRepository;

    public WeatherServiceImpl(WeatherRepository weatherRepository, WeatherStationRepository weatherStationRepository) {
        this.weatherRepository = weatherRepository;
        this.weatherStationRepository = weatherStationRepository;
    }

    @Override
    public WeatherRecord getLatestWeather(String uid) {
        Optional<WeatherStation> opt = weatherStationRepository.findByDeviceUid(uid);
        if (opt.isEmpty()) return null;
        WeatherStation ws = opt.get();
        Optional<WeatherRecord> weather = weatherRepository.findTopByStationOrderByTimestampDesc(ws);
        return weather.orElse(null);
    }
}
