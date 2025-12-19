package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.viewmodel.ActivationForm;
import be.kdg.integration3.pawth.presentation.viewmodel.WeeklyProgressViewModel;
import be.kdg.integration3.pawth.service.preferences.NotificationService;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.PreferencesService;
import be.kdg.integration3.pawth.service.dog.DogService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@PawthTiersApplied
public class DashboardController {

    private final UserService userService;
    private final DogService dogService;
    private final PreferencesService preferencesService;

    public DashboardController(UserService userService,
                               DogService dogService,
                               PreferencesService preferencesService) {
        this.userService = userService;
        this.dogService = dogService;
        this.preferencesService = preferencesService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = userService.getCurrentUser();

        log.info("{} requested dashboard", user.getName());

        if (!model.containsAttribute("activationForm")) {
            model.addAttribute("activationForm", new ActivationForm());
        }

        model.addAttribute("username", user.getUsername());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("name", user.getName());
        model.addAttribute("bio", user.getBio());
        model.addAttribute("profilePicture", user.getProfilePictureUrl());
        model.addAttribute("type", user.getUserType());
        model.addAttribute("dogCount", dogService.getCurrentUsersDogs().size());
        model.addAttribute("remindersEnabled", preferencesService.areRemindersEnabled(user));

        WeeklyProgressViewModel progress = dogService.getWeeklyProgressForUser(user.getId());
        model.addAttribute("weeklyProgress", progress);

        log.info("Dashboard rendered for user: {}", user.getUsername());

        return "dashboard";
    }
}
