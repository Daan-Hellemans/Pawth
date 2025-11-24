package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
import be.kdg.integration3.pawth.service.WalkStatisticsService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/stats")
public class WalkStatisticsController {

    private final WalkStatisticsService service;

    public WalkStatisticsController(WalkStatisticsService service) {
        this.service = service;
    }

    @GetMapping("/distance-heatmap")
    public List<DailyDistanceDto> getDistanceHeatmap(
            @RequestParam Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {

        return service.getDailyDistances(userId, startDate, endDate);
    }
}
