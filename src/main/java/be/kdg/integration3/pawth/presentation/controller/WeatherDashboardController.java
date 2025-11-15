package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.database.Weather;
import be.kdg.integration3.pawth.service.WeatherService;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class WeatherDashboardController {

    private final WeatherService weatherService;

    public WeatherDashboardController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping("/dashboard")
    public String showCurrentWeather(Model model, @RequestParam(required = false) String mac) {
        if (mac != null && !mac.trim().isEmpty()) {
            Weather currentWeather = weatherService.getLatestWeather(mac);
            model.addAttribute("weather", currentWeather);
            model.addAttribute("mac", mac);
        }
        return "dashboard";
    }

    @GetMapping("/api/latest")
    @ResponseBody
    public ResponseEntity<Weather> getLatestWeather(@RequestParam String mac) {
        Weather weather = weatherService.getLatestWeather(mac);
        if (weather != null) {
            return ResponseEntity.ok(weather);
        } else {
            return ResponseEntity.notFound().build();
        }
    }
}
