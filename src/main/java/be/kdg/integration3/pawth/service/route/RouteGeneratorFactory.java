package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.route.decorator.DogDecorator;
import be.kdg.integration3.pawth.service.route.decorator.PreferencesDecorator;
import be.kdg.integration3.pawth.service.route.decorator.WeatherDecorator;
import be.kdg.integration3.pawth.service.weather.WeatherCalculatorService;
import org.springframework.stereotype.Component;

@Component
public class RouteGeneratorFactory {
    private final BaseRouteGenerator baseGenerator;
    private final WeatherCalculatorService weatherCalculator;
    private final UserService userService;


    public RouteGeneratorFactory(BaseRouteGenerator baseGenerator,
                                WeatherCalculatorService weatherCalculator,
                                UserService userService) {
        this.baseGenerator = baseGenerator;
        this.weatherCalculator = weatherCalculator;
        this.userService = userService;
    }

    public RouteGenerator createGenerator(UserPreferences userPrefs, DogPreferences dogPrefs, boolean includeWeather) {
        RouteGenerator generator = baseGenerator;

        // weather -> dog prefs -> user prefs

        if (includeWeather) {
            generator = new WeatherDecorator(generator, weatherCalculator, userService);
        }

        if (dogPrefs != null && dogPrefs.isApplicable()) {
            generator = new DogDecorator(generator, dogPrefs);
        }

        if (userPrefs != null && userPrefs.isApplicable()) {
            generator = new PreferencesDecorator(generator, userPrefs);
        }

        return generator;
    }

    public RouteGenerator createWeatherOnlyGenerator() {
        return new WeatherDecorator(baseGenerator, weatherCalculator, userService);
    }

    public RouteGenerator createBasicGenerator() {
        return baseGenerator;
    }
}
