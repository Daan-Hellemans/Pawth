package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;

import java.time.LocalDate;
import java.util.List;

public interface WalkStatisticsRepository {
    List<DailyDistanceDto> findDailyDistances(Long userId, LocalDate startDate, LocalDate endDate);
}
