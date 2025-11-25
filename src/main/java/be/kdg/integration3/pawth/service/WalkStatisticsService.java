package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
import be.kdg.integration3.pawth.domain.WeatherDistanceDTO;
import be.kdg.integration3.pawth.domain.WeekDistanceComparisonDto;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

public interface WalkStatisticsService {
    List<DailyDistanceDto> getDailyDistances(Long userId, LocalDate start, LocalDate end);
    Timestamp[] getUserWalkDateRange(Long userId);
    double[][] getDistanceHeatmapFullHistory(Long userId);
    List<WeatherDistanceDTO> getWeatherDistances(Long userId);
    List<WeekDistanceComparisonDto> getDistanceParkVsStreet(Long userId);
}
