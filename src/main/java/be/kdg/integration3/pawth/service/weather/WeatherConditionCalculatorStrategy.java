package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Component
public class WeatherConditionCalculatorStrategy {

    public RouteConditions getRouteConditions(WeatherStation station) {

        if (station == null || station.getRecords() == null || station.getRecords().isEmpty()) {
            return RouteConditions.ACCEPTABLE;
        }

        List<WeatherRecord> allRecords = station.getRecords();
        LocalDateTime oneMonthAgo = LocalDateTime.now().minusMonths(1);

        List<WeatherRecord> monthlyRecords = allRecords.stream()
                .filter(r -> r.getTimestamp().isAfter(oneMonthAgo))
                .toList();

        if (monthlyRecords.isEmpty()) {
            return RouteConditions.NOT_OPTIMAL;
        }

        WeatherRecord latest = monthlyRecords.stream()
                .max(Comparator.comparing(WeatherRecord::getTimestamp))
                .orElseThrow();

        double avgTemp = monthlyRecords.stream().mapToDouble(WeatherRecord::getTemperatureCelsius).average().orElse(0);
        double avgHumidity = monthlyRecords.stream().mapToInt(WeatherRecord::getHumidityPercent).average().orElse(0);
        double avgPressure = monthlyRecords.stream().mapToDouble(WeatherRecord::getPressureHPa).average().orElse(0);
        double avgAq = monthlyRecords.stream().mapToInt(WeatherRecord::getAqIndex).average().orElse(0);
        double avgUv = monthlyRecords.stream().mapToDouble(WeatherRecord::getUvIndex).average().orElse(0);

        int score = 0;

        if (latest.getTemperatureCelsius() > avgTemp) score++;
        if (latest.getHumidityPercent() > avgHumidity) score++;
        if (latest.getPressureHPa() > avgPressure) score++;
        if (latest.getAqIndex() > avgAq) score++;
        if (latest.getUvIndex() > avgUv) score++;

        if (score >= 4) {
            return RouteConditions.EXCELLENT;
        } else if (score >= 2) {

            return RouteConditions.ACCEPTABLE;
        } else {

            return RouteConditions.NOT_OPTIMAL;
        }
    }
}
