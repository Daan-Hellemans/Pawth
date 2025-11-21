package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.database.User;
import be.kdg.integration3.pawth.domain.database.WeatherRecord;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Controller
public class DashboardController {

    private final WeatherService weatherService;
    private final UserService userService;

    public DashboardController(WeatherService weatherService, UserService userService) {
        this.weatherService = weatherService;
        this.userService = userService;
    }

    @GetMapping("/")
    public String home(Authentication authentication) {
        // TODO: Move and redirect to the actual home page!
        if (authentication != null && authentication.isAuthenticated())
            return "redirect:/dashboard";
        return "redirect:/auth/login";
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        User user = userService.getCurrentUser();

        if (user == null) {
            //PLACEHOLDER DATA SO YOU DONT HAVE TO LOGIN
            model.addAttribute("username", "Guest");
            model.addAttribute("email", "guest@example.com");
            model.addAttribute("name", "Demo User");
            model.addAttribute("bio", "Logged out");
            model.addAttribute("profilePicture", "/images/placeholder_user.jpg");
            model.addAttribute("dogCount", 10);
            return "dashboard";
        }

        model.addAttribute("username", user.getUsername());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("name", user.getName());
        model.addAttribute("bio", user.getBio());
        model.addAttribute("profilePicture", user.getProfilePictureUrl());
        //TODO: replacee hardcoded value
        model.addAttribute("dogCount", 2);
        return "dashboard";
    }

    @GetMapping("/dashboard/weather")
    public String weatherTab(Model model) {
        String deviceUid = "DEVSTN0001";
        model.addAttribute("deviceUid", deviceUid.trim());

//TODO
//    User user = userService.getCurrentUser();
//    WeatherStation weatherStation = weatherStationService.getWeatherStationForUser(user);
//
//    if (weatherStation != null) {
//        String deviceUid = weatherStation.getDeviceUid();
//        model.addAttribute("deviceUid", deviceUid);
//    }

        return "fragments/tabs/weather-tab :: weather-tab";
    }

    //TODO: replace mock data
    @GetMapping("/dashboard/leaderboard")
    public String leaderboardTab(Model model) {
        model.addAttribute("leaders", List.of(
                new Leader("Alice", 150),
                new Leader("Bob", 130),
                new Leader("Charlie", 120)
        ));
        return "fragments/tabs/leaderboard-tab :: leaderboard-tab";
    }

    //TODO: replace mock data
    @GetMapping("/dashboard/badges")
    public String badgesTab(Model model) {
        model.addAttribute("badges", List.of(
                new Badge("Top Walker", "/images/badge1.png"),
                new Badge("Weather Master", "/images/badge2.png")
        ));
        return "fragments/tabs/badges-tab :: badges-tab";
    }

    @GetMapping("/api/latest")
    @ResponseBody
        public ResponseEntity<WeatherRecord> getLatestWeather(@RequestParam String deviceUid) {
        WeatherRecord weatherRecord = weatherService.getLatestWeather(deviceUid);
        return (weatherRecord != null)
                ? ResponseEntity.ok(weatherRecord)
                : ResponseEntity.notFound().build();
    }

    //TODO: dummy records for demo purpose, remove when done
    record Leader(String username, int points) {
    }

    record Badge(String name, String iconUrl) {
    }
}
