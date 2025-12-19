package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.user.LeaderboardRow;
import be.kdg.integration3.pawth.service.leaderboard.LeaderboardService;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/dashboard/leaderboard")
@PawthTiersApplied
public class DashboardLeaderboardController {

    private final LeaderboardService leaderboardService;
    private final UserService userService;

    public DashboardLeaderboardController(LeaderboardService leaderboardService,
                                         UserService userService) {
        this.leaderboardService = leaderboardService;
        this.userService = userService;
    }

    @GetMapping
    public String leaderboardTab(@RequestParam(defaultValue = "0", name = "page") int page,
                                 @RequestParam(required = false, name = "q") String searchQuery,
                                 @RequestParam(required = false, name = "o") String sortOrder,
                                 Model model) {
        String processedOrder = leaderboardService.processOrderQuery(sortOrder);

        log.info("Leaderboard requested (page {}) with query: '{}', order: '{}'",
                 page, searchQuery, processedOrder);

        Page<LeaderboardRow> entriesPage = leaderboardService.getLeaderboard(
            page,
            10,
            searchQuery,
            processedOrder
        );

        model.addAttribute("weekRange", leaderboardService.getWeekRange());
        model.addAttribute("currentUser", userService.getCurrentUser().getName());
        model.addAttribute("entries", entriesPage.getContent());
        model.addAttribute("totalPages", entriesPage.getTotalPages());
        model.addAttribute("page", page);
        model.addAttribute("searchQuery", searchQuery);
        model.addAttribute("sortQuery", sortOrder);

        return "fragments/tabs/leaderboard-tab :: leaderboard-tab";
    }
}
