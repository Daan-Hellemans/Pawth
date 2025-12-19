package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.presentation.viewmodel.ActivationForm;
import be.kdg.integration3.pawth.service.preferences.PreferencesService;
import be.kdg.integration3.pawth.service.tier.TierService;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.weather.WeatherService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

import java.util.Optional;

@Slf4j
@Controller
@RequestMapping("/dashboard/weather")
@PawthTiersApplied
public class WeatherStationController {

    private final WeatherService weatherService;
    private final UserService userService;
    private final TierService tierService;
    private final PreferencesService preferencesService;

    public WeatherStationController(WeatherService weatherService,
                                   UserService userService,
                                   TierService tierService,
                                   PreferencesService preferencesService) {
        this.weatherService = weatherService;
        this.userService = userService;
        this.tierService = tierService;
        this.preferencesService = preferencesService;
    }

    @GetMapping
    public String weatherTab(Model model,
                            @RequestParam(required = false, name = "lon") Double lon,
                            @RequestParam(required = false, name = "lat") Double lat) {
        User user = userService.getCurrentUser();

        Optional<WeatherStation> stationOpt = weatherService.findStationByUser(user);

        if (stationOpt.isEmpty() && tierService.getCurrentTier().isSeesWeather() && lon != null && lat != null) {
            stationOpt = weatherService.findClosestStationByUser(user, lon, lat);
            model.addAttribute("public", true);
        }

        if (stationOpt.isEmpty()) {
            model.addAttribute("activationForm", new ActivationForm());
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }

        WeatherStation station = stationOpt.get();
        model.addAttribute("deviceUid", station.getDeviceUid());
        model.addAttribute("userTimezone", preferencesService.getUserTimezone(user));

        return "fragments/tabs/weather-tab :: weather-tab";
    }

    @PostMapping("/activate")
    public String activate(@Valid @ModelAttribute("activationForm") ActivationForm form,
                          BindingResult result,
                          Model model) {
        User user = userService.getCurrentUser();
        model.addAttribute("activationForm", form);

        if (result.hasErrors()) {
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }

        boolean success = weatherService.activateStation(
            form.getActivationCode(),
            form.getLongitude(),
            form.getLatitude(),
            user
        );

        if (!success) {
            model.addAttribute("activationError", "Invalid activation code or station already linked.");
            return "fragments/tabs/register-station-tab :: register-station-tab";
        }

        Optional<WeatherStation> stationOptional = weatherService.findStationByUser(user);
        stationOptional.ifPresent(station -> model.addAttribute("deviceUid", station.getDeviceUid()));

        return "fragments/tabs/weather-tab :: weather-tab";
    }
}
