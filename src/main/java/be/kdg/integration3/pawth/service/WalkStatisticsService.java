package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.dtos.*;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

public interface WalkStatisticsService {
    List<DailyDistanceDto> getDailyDistances(Long userId, LocalDate start, LocalDate end);
    Timestamp[] getUserWalkDateRange(Long userId);
    double[][] getDistanceHeatmapFullHistory(Long userId);
    List<WeatherDistanceDTO> getWeatherDistances(Long userId);
    List<WeekDistanceComparisonDto> getDistanceParkVsStreet(Long userId);
    List<WeeklyGoalProgressDto> getProgress(Long userId);
    List<WalkConditionCountDto> getWalkConditionCounts(Long userId);
    List<Dog> getDogs(Long userId);
}
