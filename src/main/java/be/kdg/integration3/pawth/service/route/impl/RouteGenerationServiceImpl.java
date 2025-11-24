package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.route.OSRMService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.strategy.WeatherRouteGenerationStrategy;
import be.kdg.integration3.pawth.service.weather.WeatherConditionCalculatorStrategy;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RouteGenerationServiceImpl implements RouteGenerationService {

    private final OSRMService osrmService;
    private final WeatherRouteGenerationStrategy strategy;
    private final WeatherConditionCalculatorStrategy weatherConditionCalculator;
    private final UserService userService;

    public RouteGenerationServiceImpl(OSRMService osrmService,
                                      WeatherConditionCalculatorStrategy weatherConditionCalculator, WeatherRouteGenerationStrategy strategy,
                                      UserService userService) {
        this.osrmService = osrmService;
        this.weatherConditionCalculator = weatherConditionCalculator;
        this.strategy = strategy;
        this.userService = userService;

    }

    @Override
    public GeneratedRoute generateRoute(Point start, Point finish) {
        try {
            GeneratedRoute route = new GeneratedRoute();
            String firstHalf = osrmService.fetchRoute(start, finish);
            String secondHalf = osrmService.fetchRoute(finish, start);

            route.setFirstHalf(osrmService.parseRoute(firstHalf));
            route.setSecondHalf(osrmService.parseRoute(secondHalf));

            route.setDistance(osrmService.parseDouble(firstHalf, "distance")
                    + osrmService.parseDouble(secondHalf, "distance"));
            route.setDuration(osrmService.parseDouble(firstHalf, "duration")
                    + osrmService.parseDouble(secondHalf, "duration"));

            return route;
        } catch (JsonProcessingException e) {
            log.error("JSON Processing Exception - OSRM response incomprehensible");
            return null;
        }
    }

    @Override
    public GeneratedRoute generateRoute(Point start, int targetDistance) {
        return strategy.generate(start, targetDistance, this, null,null);
    }
}