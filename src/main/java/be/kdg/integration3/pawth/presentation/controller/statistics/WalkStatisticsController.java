package be.kdg.integration3.pawth.presentation.controller.statistics;

import be.kdg.integration3.pawth.presentation.dtos.WalkConditionCountDTO;
import be.kdg.integration3.pawth.presentation.dtos.WeatherDistanceDTO;
import be.kdg.integration3.pawth.presentation.dtos.WeekDistanceComparisonDTO;
import be.kdg.integration3.pawth.presentation.dtos.WeeklyGoalProgressDTO;
import be.kdg.integration3.pawth.service.WalkStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/stats")
public class WalkStatisticsController {

    private final WalkStatisticsService service;

    public WalkStatisticsController(WalkStatisticsService service) {
        this.service = service;
    }

    @GetMapping("/distance-heatmap")
    public double[][] getDistanceHeatmap(@RequestParam("userId") Long userId) {
        log.info("User requested distance heatmap");
        return service.getDistanceHeatmapFullHistory(userId);
    }

    @GetMapping("/weather-vs-distance")
    public List<WeatherDistanceDTO> getWeatherVsDistance(@RequestParam("userId") Long userId) {
        log.info("User requested weather vs distance chart");
        return service.getWeatherDistances(userId);
    }

    @GetMapping("/distance-park-street")
    public List<WeekDistanceComparisonDTO> getDistanceParkStreet(@RequestParam("userId") Long userId) {
        log.info("User requested distance in park vs on street");
        return service.getDistanceParkVsStreet(userId);
    }

    @GetMapping("/distance-goal")
    public List<WeeklyGoalProgressDTO> getDistanceGoal(@RequestParam("dogId") Long dogId) {
        log.info("User requested distance goal graphic");
        return service.getProgress(dogId);
    }

    @GetMapping("/conditions-count")
    public List<WalkConditionCountDTO> getWalkConditionsCount(@RequestParam("userId") Long userId) {
        log.info("User requested conditions piechart");
        return service.getWalkConditionCounts(userId);
    }
}
