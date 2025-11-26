package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.*;
import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.repository.WalkStatisticsRepository;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

import static java.time.temporal.ChronoUnit.DAYS;

@Service
public class WalkStatisticsServiceImpl implements WalkStatisticsService {

    private final WalkStatisticsRepository repo;

    public WalkStatisticsServiceImpl(WalkStatisticsRepository repo) {
        this.repo = repo;
    }

    @Override
    public List<DailyDistanceDto> getDailyDistances(Long userId, LocalDate start, LocalDate end) {
        return repo.findDailyDistances(userId, start, end);
    }

    @Override
    public Timestamp[] getUserWalkDateRange(Long userId) {
        Timestamp min = repo.findMinWalkStartedAt(userId);
        Timestamp max = repo.findMaxWalkStartedAt(userId);
        return new Timestamp[] {min, max};
    }

    @Override
    public double[][] getDistanceHeatmapFullHistory(Long userId) {
        Timestamp[] dateRange = getUserWalkDateRange(userId);

        if (dateRange == null || dateRange.length == 0) {
            return new double[0][0];
        }

        LocalDate startDate = dateRange[0].toLocalDateTime().toLocalDate();
        LocalDate endDate = dateRange[1].toLocalDateTime().toLocalDate().plusDays(1);

        List<DailyDistanceDto> dailyDistances = getDailyDistances(userId, startDate, endDate);

        int totalDays = (int) DAYS.between(startDate, endDate);
        int weeks = (int) Math.ceil(totalDays / 7.0);
        double[][] heatmap = new double[weeks][7];

        for (DailyDistanceDto dto : dailyDistances) {
            LocalDate date = dto.getDate();
            int daysSinceStart = (int) DAYS.between(startDate, date);
            int week = daysSinceStart / 7;
            int dayOfWeek = date.getDayOfWeek().getValue() % 7;
            heatmap[week][dayOfWeek] = dto.getTotalDistanceMeters();
        }

        return heatmap;
    }

    @Override
    public List<WeatherDistanceDTO> getWeatherDistances(Long userId) {
        List<WeatherDistanceDTO> data = repo.findWeatherDistances(userId);
        return data;
    }

    @Override
    public List<WeekDistanceComparisonDto> getDistanceParkVsStreet(Long userId) {
        return repo.getDistanceParkVsStreet(userId);
    }

    @Override
    public List<WeeklyGoalProgressDto> getProgress(Long dogId) {
        return repo.getWeeklyGoalProgress(dogId);
    }

    @Override
    public List<WalkConditionCountDto> getWalkConditionCounts(Long userId) {
        return repo.getConditionCounts(userId);
    }

    @Override
    public List<Dog> getDogs(Long userId) {
        return repo.getDogs(userId);
    }
}
