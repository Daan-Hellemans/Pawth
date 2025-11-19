package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.User;
import be.kdg.integration3.pawth.domain.database.Weather;
import be.kdg.integration3.pawth.domain.database.WeatherStation;

import java.util.Optional;

public interface WeatherService {
    Weather getLatestWeather(String uid);
    boolean activateStation(String activationCode, User user);
    Optional<WeatherStation> findStationByActivationCode(String activationCode);
    Optional<WeatherStation> findStationByUser(User user);
}
