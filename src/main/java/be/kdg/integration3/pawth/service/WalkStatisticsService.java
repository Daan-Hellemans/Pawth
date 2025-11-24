package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
import be.kdg.integration3.pawth.repository.WalkStatisticsRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class WalkStatisticsService {

    private final WalkStatisticsRepository repo;

    public WalkStatisticsService(WalkStatisticsRepository repo) {
        this.repo = repo;
    }

    public List<DailyDistanceDto> getDailyDistances(Long userId, LocalDate start, LocalDate end) {
        return repo.findDailyDistances(userId, start, end);
    }
}
