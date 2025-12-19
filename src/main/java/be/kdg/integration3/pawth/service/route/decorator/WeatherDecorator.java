package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteGenerator;
import be.kdg.integration3.pawth.service.weather.WeatherCalculatorService;
import jakarta.transaction.Transactional;
import java.util.List;

public class WeatherDecorator extends RouteGeneratorDecorator {
    private final WeatherCalculatorService weatherCalculator;
    private final UserService userService;

    public WeatherDecorator(RouteGenerator delegate, WeatherCalculatorService weatherCalculator, UserService userService) {
        super(delegate);
        this.weatherCalculator = weatherCalculator;
        this.userService = userService;
    }

    @Override
    @Transactional
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator) {
        User user = userService.getCurrentUser();
        WeatherStation station = user.getWeatherStation();
        if (station == null)
            return delegate.generate(start, targetDistance, generator);

        List<WeatherRecord> records = station.getRecords();
        RouteConditions routeCondition = weatherCalculator.getRouteConditions(records);

        int adjustedTarget = switch (routeCondition) {
            case EXCELLENT -> (int) (targetDistance * 1.25);
            case ACCEPTABLE -> targetDistance;
            case NOT_OPTIMAL -> (int) (targetDistance * 0.75);
            case null -> targetDistance;
        };

        return delegate.generate(start, adjustedTarget, generator);
    }
}
