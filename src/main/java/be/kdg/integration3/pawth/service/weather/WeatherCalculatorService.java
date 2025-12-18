package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import java.util.List;

public interface WeatherCalculatorService {
    RouteConditions getRouteConditions(WeatherStation station);

    RouteConditions getRouteConditions(List<WeatherRecord> allRecords);
}
