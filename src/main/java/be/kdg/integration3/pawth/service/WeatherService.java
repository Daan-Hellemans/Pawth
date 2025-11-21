package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.weather.WeatherRecord;

public interface WeatherService {
    WeatherRecord getLatestWeather(String uid);
}
