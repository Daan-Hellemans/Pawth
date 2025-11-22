package be.kdg.integration3.pawth;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.user.UserType;
import be.kdg.integration3.pawth.domain.weather.WeatherRecord;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.domain.weather.WeatherStationStatus;
import be.kdg.integration3.pawth.repository.UserRepository;
import be.kdg.integration3.pawth.repository.WeatherRepository;
import be.kdg.integration3.pawth.repository.WeatherStationRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

@Component
public class Runner implements CommandLineRunner {

    private final UserRepository userRepository;
    private final WeatherStationRepository weatherStationRepository;
    private final WeatherRepository weatherRepository;

    public Runner(UserRepository userRepository, WeatherStationRepository weatherStationRepository, WeatherRepository weatherRepository) {
        this.userRepository = userRepository;
        this.weatherStationRepository = weatherStationRepository;
        this.weatherRepository = weatherRepository;
    }

    @Override
    public void run(String... args) {
        User u1 = new User();
        u1.setUsername("johndoe2");
        u1.setEmail("johndoe2@example.com");
        u1.setProfilePictureUrl("picture.png");
        u1.setName("John Doe II");
        u1.setBio("no bio...");
        u1.setCreatedOn(LocalDateTime.now());
        u1.setUserType(UserType.ADMIN);
        u1.setPasswordHash("cxzvcvxzv....");
        userRepository.save(u1);
    }
}
