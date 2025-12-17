package be.kdg.integration3.pawth.presentation.controller.api;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.service.weather.WeatherService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Slf4j
@RestController
@RequestMapping("/dashboard/latest")
@PawthTiersApplied
public class WeatherApiController {

    private final WeatherService weatherService;

    public WeatherApiController(WeatherService weatherService) {
        this.weatherService = weatherService;
    }

    @GetMapping
    public ResponseEntity<WeatherRecord> getLatestWeather(@RequestParam("deviceUid") String deviceUid) {
        log.debug("Fetching latest weather for device: {}", deviceUid);

        WeatherRecord weather = weatherService.getLatestWeather(deviceUid);

        return (weather != null)
                ? ResponseEntity.ok(weather)
                : ResponseEntity.notFound().build();
    }
}
