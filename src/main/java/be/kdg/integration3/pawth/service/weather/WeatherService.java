package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;

import java.util.Optional;

public interface WeatherService {
    WeatherRecord getLatestWeather(String uid);
    boolean activateStation(String activationCode, double longitude, double latitude, User user);
    Optional<WeatherStation> findStationByActivationCode(String activationCode);
    Optional<WeatherStation> findStationByUser(User user);
    Optional<WeatherStation> findClosestStationByUser(User user, double lon, double lat);
}
