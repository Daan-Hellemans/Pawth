package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.Weather;

public interface WeatherService {
    Weather getLatestWeather(String mac);
    //TODO: Weather getLatestWeather(String uid);
}
