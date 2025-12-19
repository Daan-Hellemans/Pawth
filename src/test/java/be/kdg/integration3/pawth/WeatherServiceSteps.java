package be.kdg.integration3.pawth;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.repository.weather.WeatherRepository;
import be.kdg.integration3.pawth.repository.weather.WeatherStationRepository;
import be.kdg.integration3.pawth.service.weather.WeatherServiceImpl;
import io.cucumber.java.en.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.*;

public class WeatherServiceSteps {

    private WeatherRepository weatherRepository;
    private WeatherStationRepository weatherStationRepository;
    private WeatherServiceImpl weatherService;

    private WeatherStation station;
    private WeatherRecord weatherRecord;
    private User testUser;
    private boolean activationResult;
    private WeatherRecord resultWeather;

    @Given("a weather station exists with device UID {string}")
    public void aStationExistsWithUid(String uid) {
        weatherRepository = mock(WeatherRepository.class);
        weatherStationRepository = mock(WeatherStationRepository.class);
        weatherService = new WeatherServiceImpl(weatherRepository, weatherStationRepository);

        station = new WeatherStation();
        station.setDeviceUid(uid);

        when(weatherStationRepository.findByDeviceUid(uid))
                .thenReturn(Optional.of(station));
    }

    @Given("the station has a latest weather record with temperature {int}")
    public void theStationHasLatestWeather(int temp) {
        weatherRecord = new WeatherRecord();
        weatherRecord.setTemperatureCelsius(temp);
        weatherRecord.setTimestamp(LocalDateTime.now());

        when(weatherRepository.findTopByStationOrderByTimestampDesc(station))
                .thenReturn(Optional.of(weatherRecord));
    }

    @When("I request the latest weather for device UID {string}")
    public void iRequestLatestWeather(String uid) {
        resultWeather = weatherService.getLatestWeather(uid);
    }

    @Then("the returned temperature should be {int}")
    public void temperatureShouldBe(int expected) {
        assertThat(resultWeather).isNotNull();
        assertThat(resultWeather.getTemperatureCelsius()).isEqualTo(expected);
    }


    @Given("a weather station exists with activation code {string}")
    public void stationExistsWithActivationCode(String code) {
        weatherRepository = mock(WeatherRepository.class);
        weatherStationRepository = mock(WeatherStationRepository.class);
        weatherService = new WeatherServiceImpl(weatherRepository, weatherStationRepository);

        station = new WeatherStation();
        station.setActivationCode(code);

        when(weatherStationRepository.findByActivationCode(code))
                .thenReturn(Optional.of(station));
    }

    @Given("the station is not yet registered")
    public void stationNotRegistered() {
        station.setRegisteredUser(null);
    }

    @Given("no weather station exists with activation code {string}")
    public void noStationWithActivationCode(String code) {
        weatherRepository = mock(WeatherRepository.class);
        weatherStationRepository = mock(WeatherStationRepository.class);
        weatherService = new WeatherServiceImpl(weatherRepository, weatherStationRepository);

        when(weatherStationRepository.findByActivationCode(code))
                .thenReturn(Optional.empty());
    }

    @Given("the station is already registered by user {string}")
    public void stationAlreadyRegistered(String username) {
        User existingUser = new User();
        existingUser.setUsername(username);
        station.setRegisteredUser(existingUser);
    }

    @When("I activate the station with code {string} for user {string} at latitude {double} and longitude {double}")
    public void iActivateStation(String code, String username, double latitude, double longitude) {
        testUser = new User();
        testUser.setUsername(username);
        activationResult = weatherService.activateStation(code, longitude, latitude, testUser);
    }

    @Then("the activation result should be true")
    public void activationTrue() {
        assertThat(activationResult).isTrue();
        verify(weatherStationRepository, times(1)).save(station);
    }

    @Then("the activation result should be false")
    public void activationFalse() {
        assertThat(activationResult).isFalse();
        verify(weatherStationRepository, never()).save(Mockito.any());
    }
}
