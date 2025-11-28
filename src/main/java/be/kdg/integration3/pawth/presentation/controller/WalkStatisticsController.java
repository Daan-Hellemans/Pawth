package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.dtos.WalkConditionCountDto;
import be.kdg.integration3.pawth.domain.dtos.WeatherDistanceDTO;
import be.kdg.integration3.pawth.domain.dtos.WeekDistanceComparisonDto;
import be.kdg.integration3.pawth.domain.dtos.WeeklyGoalProgressDto;
import be.kdg.integration3.pawth.service.WalkStatisticsService;
import be.kdg.integration3.pawth.service.WalkStatisticsServiceImpl;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class WalkStatisticsController {

    private final WalkStatisticsService service;

    public WalkStatisticsController(WalkStatisticsServiceImpl service) {
        this.service = service;
    }

    @GetMapping("/distance-heatmap")
    public double[][] getDistanceHeatmap(@RequestParam("userId") Long userId) {
        return service.getDistanceHeatmapFullHistory(userId);
    }

    @GetMapping("/weather-vs-distance")
    public List<WeatherDistanceDTO> getWeatherVsDistance(@RequestParam("userId") Long userId) {
        return service.getWeatherDistances(userId);
    }

    @GetMapping("/distance-park-street")
    public List<WeekDistanceComparisonDto> getDistanceParkStreet(@RequestParam("userId") Long userId) {
        return service.getDistanceParkVsStreet(userId);
    }

    @GetMapping("/distance-goal")
    public List<WeeklyGoalProgressDto> getDistanceGoal(@RequestParam("dogId") Long dogId) {
        return service.getProgress(dogId);
    }

    @GetMapping("/conditions-count")
    public List<WalkConditionCountDto> getWalkConditionsCount(@RequestParam("userId") Long userId) {
        return service.getWalkConditionCounts(userId);
    }
}
