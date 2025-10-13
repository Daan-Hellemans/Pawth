package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.Weather;

public interface WeatherService {
    Weather getLatestWeather(String mac);
}
