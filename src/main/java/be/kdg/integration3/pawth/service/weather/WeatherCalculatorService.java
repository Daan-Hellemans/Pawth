package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;

public interface WeatherCalculatorService {

    RouteConditions getRouteConditions(WeatherStation station);
}
