package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteService;
import be.kdg.integration3.pawth.service.weather.WeatherConditionCalculatorStrategy;
import lombok.Setter;
import org.springframework.stereotype.Component;

@Component("weatherRouteStrategy")
public class WeatherRouteGenerationStrategy implements RouteGenerationStrategy {

    private static final int R = 6_371_000;
    private static final int MIN_DIST_ERR = 50;
    private static final double MIN_DIST_PCT = .15;
    private static final int ATTEMPTS = 10;


    @Setter
    private WeatherConditionCalculatorStrategy weatherCalculator;
    private UserService userService;

    public WeatherRouteGenerationStrategy(WeatherConditionCalculatorStrategy weatherCalculator, UserService userService) {
        this.weatherCalculator = weatherCalculator;
        this.userService = userService;
    }


    private Point movePoint(Point start, double dist, double degree) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lon1 = Math.toRadians(start.getLongitude());

        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(dist / R)
                + Math.cos(lat1) * Math.sin(dist / R) * Math.cos(degree));
        double lon2 = lon1 + Math.atan2(Math.sin(degree) * Math.sin(dist / R) * Math.cos(lat1),
                Math.cos(dist / R) - Math.sin(lat1) * Math.sin(lat2));

        return new Point(Math.toDegrees(lat2), Math.toDegrees(lon2));
    }

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator, UserPreferences userPreferences, DogPreferences dogPreferences) {

        User user = userService.getCurrentUser();
        WeatherStation station = user.getWeatherStation();
        RouteConditions route_condition = weatherCalculator.getRouteConditions(station);
        int adjustedTarget = switch (route_condition) {
            case EXCELLENT -> (int) (targetDistance * 1.25);
            case ACCEPTABLE -> targetDistance;
            case NOT_OPTIMAL -> (int) (targetDistance * 0.75);
            case null -> targetDistance;
        };

        GeneratedRoute route, bestRoute = null;

        int tolerance = (int) Math.min(MIN_DIST_ERR, adjustedTarget * MIN_DIST_PCT);
        double lowestDifference = Double.MAX_VALUE;
        double currentDistance = adjustedTarget / 2.0;

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Point finish = movePoint(start, currentDistance, Math.random() * 2 * Math.PI);

            route = generator.generateRoute(start, finish);
            if (route == null) continue;

            double difference = Math.abs(route.getDistance() - adjustedTarget);
            if (difference <= tolerance) return route;

            if (difference < lowestDifference) {
                lowestDifference = difference;
                bestRoute = route;
            }

            if (route.getDistance() > adjustedTarget) {
                currentDistance *= 1 - MIN_DIST_PCT * 2;
            } else {
                currentDistance *= 1 + MIN_DIST_PCT * 2;
            }
        }

        return bestRoute;
    }

}
