package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.presentation.dtos.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

public interface WalkStatisticsService {
    List<DailyDistanceDTO> getDailyDistances(Long userId, LocalDate start, LocalDate end);
    Timestamp[] getUserWalkDateRange(Long userId);
    double[][] getDistanceHeatmapFullHistory(Long userId);
    List<WeatherDistanceDTO> getWeatherDistances(Long userId);
    List<WeekDistanceComparisonDTO> getDistanceParkVsStreet(Long userId);
    List<WeeklyGoalProgressDTO> getProgress(Long userId);
    List<WalkConditionCountDTO> getWalkConditionCounts(Long userId);
    List<Dog> getDogs(Long userId);
}
