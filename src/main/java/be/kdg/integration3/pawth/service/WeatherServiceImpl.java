package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.Weather;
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
//TODO: Replace with this once the weather station uses the device uid instead of MAC
//  public Weather getLatestWeather(String uid) {
//      Optional<WeatherStation> weatherStationOptional = weatherStationRepository.findByUid(uid);
    public Weather getLatestWeather(String mac) {
        Optional<WeatherStation> weatherStationOptional = weatherStationRepository.findByMac(mac);
        if (weatherStationOptional.isEmpty()) {
            return null;
        }
        WeatherStation weatherStation = weatherStationOptional.get();
        Optional<Weather> weatherOptional = weatherRepository.findTopByStationOrderByTimestampDesc(weatherStation);

        return weatherOptional.orElse(null);

    }

}
