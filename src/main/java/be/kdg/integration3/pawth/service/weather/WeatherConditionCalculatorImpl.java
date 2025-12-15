package be.kdg.integration3.pawth.service.weather;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;

@Component
public class WeatherConditionCalculatorImpl implements WeatherCalculatorService {

    private static final Logger logger = LoggerFactory.getLogger(WeatherConditionCalculatorImpl.class);

    private final RainPredictionService rainPredictionService;

    public WeatherConditionCalculatorImpl(RainPredictionService rainPredictionService) {
        this.rainPredictionService = rainPredictionService;
    }

    @Override
    public RouteConditions getRouteConditions(WeatherStation station) {
        if (station == null || station.getRecords() == null || station.getRecords().isEmpty()) {
            logger.info("No weather station data found. Returning ACCEPTABLE.");
            return RouteConditions.ACCEPTABLE;
        }

        List<WeatherRecord> allRecords = station.getRecords();

        // Log all loaded weather records
        logger.info("Loaded {} weather records:", allRecords.size());
        for (WeatherRecord record : allRecords) {
            logger.info("Timestamp: {}, Temp: {}°C, Pressure: {} hPa, Humidity: {}%, UV: {}, AQ: {}",
                    record.getTimestamp(),
                    record.getTemperatureCelsius(),
                    record.getPressureHPa(),
                    record.getHumidityPercent(),
                    record.getUvIndex(),
                    record.getAqIndex()
            );
        }

        try {
            float[] features = prepareFeatures(allRecords);
            logger.info("Prepared feature array for ONNX model: {}", java.util.Arrays.toString(features));

            float rainProbability = rainPredictionService.predictRainProbability(features);

            logger.info("Predicted rain probability: {}%", rainProbability * 100);

            if (rainProbability >= 0.7f) {
                return RouteConditions.NOT_OPTIMAL;
            } else if (rainProbability >= 0.3f) {
                return RouteConditions.ACCEPTABLE;
            } else {
                return RouteConditions.EXCELLENT;
            }

        } catch (Exception e) {
            logger.error("Error predicting rain probability", e);
            return RouteConditions.ACCEPTABLE;
        }
    }

    private float[] prepareFeatures(List<WeatherRecord> records) {
        List<WeatherRecord> sortedRecords = records.stream()
                .sorted(Comparator.comparing(WeatherRecord::getTimestamp).reversed())
                .toList();

        int nRecords = Math.min(6, sortedRecords.size());
        List<WeatherRecord> last6 = sortedRecords.subList(0, nRecords);

        // Reverse to oldest -> newest
        last6 = new ArrayList<>(last6);
        Collections.reverse(last6);

        float[] features = new float[26];

        for (int i = 0; i < nRecords; i++) {
            WeatherRecord r = last6.get(i);
            features[i] = (float) r.getTemperatureCelsius();
            features[i + 6] = (float) r.getPressureHPa();
            features[i + 12] = (float) r.getHumidityPercent();
        }

        // Pad remaining records with last available
        WeatherRecord lastRecord = last6.get(nRecords - 1);
        for (int i = nRecords; i < 6; i++) {
            features[i] = (float) lastRecord.getTemperatureCelsius();
            features[i + 6] = (float) lastRecord.getPressureHPa();
            features[i + 12] = (float) lastRecord.getHumidityPercent();
        }

        // Latest record timestamp & UV
        WeatherRecord latest = sortedRecords.get(0);
        LocalDateTime ts = latest.getTimestamp();
        features[18] = ts.getMonthValue();
        features[19] = ts.getDayOfMonth();
        features[20] = ts.getHour();
        features[21] = ts.getMinute();
        features[22] = (float) latest.getUvIndex();

        // Changes over time (first vs last)
        WeatherRecord firstRecord = last6.get(0);
        features[23] = (float) (lastRecord.getPressureHPa() - firstRecord.getPressureHPa());
        features[24] = (float) (lastRecord.getTemperatureCelsius() - firstRecord.getTemperatureCelsius());
        features[25] = (float) (lastRecord.getHumidityPercent() - firstRecord.getHumidityPercent());

        return features; // 1D array
    }
}
