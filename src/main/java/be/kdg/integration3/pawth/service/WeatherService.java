package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.WeatherRecord;

public interface WeatherService {
    WeatherRecord getLatestWeather(String uid);
}
