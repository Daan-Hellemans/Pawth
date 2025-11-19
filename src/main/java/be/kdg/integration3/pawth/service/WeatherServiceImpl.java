package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.User;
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
    public Weather getLatestWeather(String uid) {
        Optional<WeatherStation> stationOptional = weatherStationRepository.findByDeviceUid(uid);
        if (stationOptional.isEmpty()) return null;
        WeatherStation ws = stationOptional.get();
        Optional<Weather> weather = weatherRepository.findTopByStationOrderByTimestampDesc(ws);
        return weather.orElse(null);
    }

    @Override
    public boolean activateStation(String activationCode, User user) {
        Optional<WeatherStation> stationOptional = weatherStationRepository.findByActivationCode(activationCode);

        if (stationOptional.isEmpty()) {
            return false;
        }

        WeatherStation station = stationOptional.get();

        if (station.getRegisteredUser() != null) {
            return false;
        }

        station.setRegisteredUser(user);
        weatherStationRepository.save(station);
        return true;
    }

    @Override
    public Optional<WeatherStation> findStationByActivationCode(String activationCode) {
        return weatherStationRepository.findByActivationCode(activationCode);
    }

    @Override
    public Optional<WeatherStation> findStationByUser(User user) {
        return weatherStationRepository.findByRegisteredUser(user);
    }
}
