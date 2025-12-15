package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.LeaderboardRow;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.presentation.viewmodel.ActivationForm;
import be.kdg.integration3.pawth.presentation.viewmodel.WeeklyProgressViewModel;
import be.kdg.integration3.pawth.service.NotificationService;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.dog.DogService;
import be.kdg.integration3.pawth.service.leaderboard.LeaderboardService;
import be.kdg.integration3.pawth.service.tier.TierService;
import be.kdg.integration3.pawth.service.weather.WeatherService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@Slf4j
@Controller
@PawthTiersApplied
public class DashboardController {

    private final WeatherService weatherService;
    private final UserService userService;
    private final DogService dogService;
    private final LeaderboardService leaderboardService;
    private final NotificationService notificationService;
    private final TierService tierService;

    public DashboardController(WeatherService weatherService,
                               UserService userService,
                               DogService dogService,
                               LeaderboardService leaderboardService,
                               NotificationService notificationService,
                               TierService tierService) {
        this.weatherService = weatherService;
        this.userService = userService;
        this.dogService = dogService;
        this.leaderboardService = leaderboardService;
        this.notificationService = notificationService;
        this.tierService = tierService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            return "redirect:/dashboard";
        }
        return "redirect:/auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = userService.getCurrentUser();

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

        UserPreferences prefs = user.getPreferences();
        boolean remindersEnabled =
                prefs != null && Boolean.TRUE.equals(prefs.getRemindersEnabled());
        model.addAttribute("remindersEnabled", remindersEnabled);

        WeeklyProgressViewModel progress = dogService.getWeeklyProgressForUser(user.getId());
        model.addAttribute("weeklyProgress", progress);

        return "dashboard";
    }

    @GetMapping("/dashboard/weather")
    public String weatherTab(Model model, @RequestParam(required = false, name = "lon") Double lon, @RequestParam(required = false, name = "lat") Double lat) {
        User user = userService.getCurrentUser();
        Tier tier = tierService.getCurrentTier();

        Optional<WeatherStation> stationOpt = weatherService.findStationByUser(user);

        if (stationOpt.isEmpty() && tier.isSeesWeather() && lon != null && lat != null) {
            stationOpt = weatherService.findClosestStationByUser(user, lon, lat);
            model.addAttribute("public", true);
        }

        if (stationOpt.isEmpty()) {
            model.addAttribute("activationForm", new ActivationForm());
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }

        WeatherStation station = stationOpt.get();
        model.addAttribute("deviceUid", station.getDeviceUid());
        model.addAttribute("userTimezone", getUserTimezone(user));

        return "fragments/tabs/weather-tab :: weather-tab";
    }

    @PostMapping("/dashboard/weather/activate")
    public String activate(
            @Valid @ModelAttribute("activationForm") ActivationForm form,
            BindingResult result,
            Model model) {

        User user = userService.getCurrentUser();
        model.addAttribute("activationForm", form);

        if (result.hasErrors()) {
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }

        boolean success = weatherService.activateStation(form.getActivationCode(), user);

        if (!success) {
            model.addAttribute("activationError", "Invalid activation code or station already linked.");
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }
        Optional<WeatherStation> stationOptional = weatherService.findStationByUser(user);
        stationOptional.ifPresent(station -> model.addAttribute("deviceUid", station.getDeviceUid()));

        return "fragments/tabs/weather-tab :: weather-tab";
    }

    @GetMapping("/dashboard/leaderboard")
    public String leaderboardTab(@RequestParam(defaultValue = "0", name = "page") int page,
                                 @RequestParam(required = false, name = "q") String q,
                                 @RequestParam(required = false, name = "o") String o,
                                 Model model) {
        o = leaderboardService.processOrderQuery(o);
        log.info("Leaderboard requested (p{}) { q: '{}', o: '{}' }", page, q, o);
        Page<LeaderboardRow> entriesPage = leaderboardService.getLeaderboard(page, 10, q, o);
        model.addAttribute("weekRange", leaderboardService.getWeekRange());
        model.addAttribute("currentUser", userService.getCurrentUser().getName());
        model.addAttribute("entries", entriesPage.getContent());
        model.addAttribute("totalPages", entriesPage.getTotalPages());
        model.addAttribute("page", page);
        model.addAttribute("searchQuery", q);
        model.addAttribute("sortQuery", o);
        return "fragments/tabs/leaderboard-tab :: leaderboard-tab";
    }

    @GetMapping("/dashboard/badges")
    public String badgesTab(Model model) {
        User user = userService.getCurrentUser();

        if (user == null) {
            model.addAttribute("achievements", List.of());
            return "fragments/tabs/badges-tab :: badges-tab";
        }

        List<EarnedBadge> earnedBadges = userService.getUserBadges(user);

        List<Achievement> achievements = earnedBadges.stream()
                .map(EarnedBadge::getBadge)
                .filter(e -> tierService.getCurrentTier().isHasBadges())
                .toList();

        model.addAttribute("achievements", achievements);
        model.addAttribute("currentUser", user);

        return "fragments/tabs/badges-tab :: badges-tab";
    }

    @GetMapping("/dashboard/latest")
    @ResponseBody
    public ResponseEntity<WeatherRecord> getLatestWeather(@RequestParam("deviceUid") String deviceUid) {
        WeatherRecord weather = weatherService.getLatestWeather(deviceUid);
        return (weather != null)
                ? ResponseEntity.ok(weather)
                : ResponseEntity.notFound().build();
    }

    // Polling endpoint for scheduled reminders
    @GetMapping("/api/reminders/latest")
    @ResponseBody
    public ResponseEntity<String> latestReminder() {
        User user = userService.getCurrentUser();
        return notificationService.getLatestReminder(user.getId())
                .map(msg -> {
                    notificationService.clearLatestReminder(user.getId());
                    return ResponseEntity.ok(msg);
                })
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    private String getUserTimezone(User user) {
        if (user.getPreferences() != null && user.getPreferences().getTimezoneCode() != null) {
            return user.getPreferences().getTimezoneCode();
        }
        return "UTC";
    }
}
