package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.WalkStatisticsService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.Month;

@Controller
@RequestMapping("/stats")
public class StatsPageController {
    private WalkStatisticsService walkStatisticsService;
    private UserService userService;

    public StatsPageController(WalkStatisticsService walkStatisticsService, UserService userService) {
        this.walkStatisticsService = walkStatisticsService;
        this.userService = userService;
    }

    @GetMapping("/heatmap")
    public String showStatistics(Model model) {
        Long userId = userService.getCurrentUser().getId();
        double[][] heatmap = walkStatisticsService.getDistanceHeatmapFullHistory(userId);
        model.addAttribute("heatmap", heatmap == null ? new double[0][0] : heatmap);
        model.addAttribute("userId", userId);
        Timestamp[] dateRange = walkStatisticsService.getUserWalkDateRange(userId);
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (dateRange != null && dateRange.length == 2 && dateRange[0] != null && dateRange[1] != null) {
            startDate = dateRange[0].toLocalDateTime().toLocalDate();
            endDate   = dateRange[1].toLocalDateTime().toLocalDate();
        }
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        return "distance-heatmap";
    }

    @GetMapping("weatherDistances")
    public String showWeatherDistances(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("userId", userId);
        return "weather-distances";
    }

    @GetMapping("/distanceParkStreet")
    public String showDistanceParkStreet(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("userId", userId);
        return "distance-park-street";
    }

    @GetMapping("/distanceGoal")
    public String showDistanceGoal(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("dogs", walkStatisticsService.getDogs(userId));
        return "distance-goal";
    }

    @GetMapping("/conditionCount")
    public String showWalkConditionsCount(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("userId", userId);
        return "conditionCount";
    }
}

