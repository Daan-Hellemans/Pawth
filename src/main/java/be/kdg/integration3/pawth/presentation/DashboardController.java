package be.kdg.integration3.pawth.presentation;

import be.kdg.integration3.pawth.domain.database.UserProfile;
import be.kdg.integration3.pawth.domain.database.Weather;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.WeatherService;
import org.springframework.http.ResponseEntity;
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

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        UserProfile user = userService.getCurrentUser();

        model.addAttribute("username", user.getUsername());
        model.addAttribute("email", user.getEmail());
        model.addAttribute("name", user.getName());
        model.addAttribute("bio", user.getBio());
        model.addAttribute("profilePicture", user.getProfilePicture());
        //TODO: replacee hardcoded value
        model.addAttribute("dogCount", 2);
        return "dashboard";
    }

    @GetMapping("/dashboard/weather")
    public String weatherTab(Model model) {
        String mac = "8c:aa:b5:ce:f1:71";   // TODO: REMOVE once UID implementation is done
        model.addAttribute("mac", mac);

//    TODO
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
    //TODO
//    public ResponseEntity<Weather> getLatestWeather(@RequestParam String deviceUid) {
//        Weather weather = weatherService.getLatestWeather(deviceUid);

        public ResponseEntity<Weather> getLatestWeather(@RequestParam String mac) {
        Weather weather = weatherService.getLatestWeather(mac);
        return (weather != null)
                ? ResponseEntity.ok(weather)
                : ResponseEntity.notFound().build();
    }

    //TODO: dummy records for demo purpose, remove when done
    record Leader(String username, int points) {
    }

    record Badge(String name, String iconUrl) {
    }
}
