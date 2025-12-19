package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/dashboard/badges")
@PawthTiersApplied
public class DashboardBadgeController {

    private final UserService userService;

    public DashboardBadgeController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String badgesTab(Model model) {
        User user = userService.getCurrentUser();
        List<Achievement> achievements = userService.getUserAchievements(user);

        model.addAttribute("achievements", achievements);
        model.addAttribute("currentUser", user);

        return "fragments/tabs/badges-tab :: badges-tab";
    }
}
