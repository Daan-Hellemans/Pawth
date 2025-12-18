package be.kdg.integration3.pawth.presentation.controller.statistics;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.WalkStatisticsService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.sql.Timestamp;
import java.time.LocalDate;

@Slf4j
@Controller
@RequestMapping("/stats")
@PawthTiersApplied
public class StatsPageController {
    private WalkStatisticsService walkStatisticsService;
    private UserService userService;

    public StatsPageController(WalkStatisticsService walkStatisticsService, UserService userService) {
        this.walkStatisticsService = walkStatisticsService;
        this.userService = userService;
    }

    @GetMapping("/main")
    public String showStatsPage(Model model){
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("userId", userId);
        model.addAttribute("dogs", walkStatisticsService.getDogs(userId));
        Timestamp[] dateRange = walkStatisticsService.getUserWalkDateRange(userId);
        LocalDate startDate = null;
        LocalDate endDate = null;
        if (dateRange != null && dateRange.length == 2 && dateRange[0] != null && dateRange[1] != null) {
            startDate = dateRange[0].toLocalDateTime().toLocalDate();
            endDate   = dateRange[1].toLocalDateTime().toLocalDate();
        }
        model.addAttribute("startDate", startDate);
        model.addAttribute("endDate", endDate);
        log.info("Requested main stats page.");
        return "statistics-main";
    }
}

