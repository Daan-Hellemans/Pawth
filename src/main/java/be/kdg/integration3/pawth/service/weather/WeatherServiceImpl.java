package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.repository.weather.WeatherRepository;
import be.kdg.integration3.pawth.repository.weather.WeatherStationRepository;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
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
        Optional<WeatherStation> stationOptional = weatherStationRepository.findByDeviceUid(uid);
        if (stationOptional.isEmpty()) return null;
        WeatherStation ws = stationOptional.get();
        Optional<WeatherRecord> weather = weatherRepository.findTopByStationOrderByTimestampDesc(ws);
        return weather.orElse(null);
    }

    @Override
    public boolean activateStation(String activationCode, double longitude, double latitude, User user) {
        Optional<WeatherStation> stationOptional = weatherStationRepository.findByActivationCode(activationCode);

        if (stationOptional.isEmpty()) {
            return false;
        }

        WeatherStation station = stationOptional.get();

        if (station.getRegisteredUser() != null) {
            return false;
        }

        station.setRegisteredUser(user);
        station.setRegisteredOn(LocalDateTime.now());
        station.setLongitude(longitude);
        station.setLatitude(latitude);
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

    @Override
    public Optional<WeatherStation> findClosestStationByUser(User user, double lon, double lat) {
        return weatherStationRepository.findClosestRunningStation(lat, lon);
    }

}
