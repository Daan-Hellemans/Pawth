package be.kdg.integration3.pawth;


import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.service.weather.RainPredictionService;
import be.kdg.integration3.pawth.service.weather.RainPredictionServiceImpl;
import be.kdg.integration3.pawth.service.weather.WeatherConditionCalculatorImpl;
import be.kdg.integration3.pawth.service.weather.WeatherCalculatorService;
import io.cucumber.java.en.*;
import org.junit.jupiter.api.Assertions;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.Mockito.*;

public class WeatherPredictionSteps {

    private RainPredictionServiceImpl rainService;
    private WeatherCalculatorService calculator;
    private List<WeatherRecord> records;
    private RouteConditions result;

    @Given("I have weather records with temperature {int}, pressure {int}, humidity {int}")
    public void iHaveWeatherRecords(int temp, int pressure, int humidity) throws Exception {
        rainService = mock(RainPredictionServiceImpl.class);
        calculator = new WeatherConditionCalculatorImpl(rainService);

        WeatherRecord record = new WeatherRecord();
        record.setTemperatureCelsius(temp);
        record.setPressureHPa(pressure);
        record.setHumidityPercent(humidity);
        record.setUvIndex(0);
        record.setTimestamp(LocalDateTime.now());

        records = new ArrayList<>();
        records.add(record);

        float rainProb;
        if (temp >= 20) rainProb = 0.1f;
        else if (temp >= 18) rainProb = 0.5f;
        else rainProb = 0.8f;

        when(rainService.predictRainProbability(any())).thenReturn(rainProb);
    }

    @Given("I have no weather records")
    public void iHaveNoWeatherRecords() throws Exception {
        rainService = mock(RainPredictionServiceImpl.class);
        calculator = new WeatherConditionCalculatorImpl(rainService);
        records = new ArrayList<>();
    }

    @When("I calculate route conditions")
    public void iCalculateRouteConditions() {
        result = calculator.getRouteConditions(records);
    }

    @Then("the route condition should be EXCELLENT")
    public void theRouteConditionShouldBeExcellent() {
        Assertions.assertEquals(RouteConditions.EXCELLENT, result);
    }

    @Then("the route condition should be ACCEPTABLE")
    public void theRouteConditionShouldBeAcceptable() {
        Assertions.assertEquals(RouteConditions.ACCEPTABLE, result);
    }

    @Then("the route condition should be NOT_OPTIMAL")
    public void theRouteConditionShouldBeNotOptimal() {
        Assertions.assertEquals(RouteConditions.NOT_OPTIMAL, result);
    }
}

