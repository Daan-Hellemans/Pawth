package be.kdg.integration3.pawth.service.preferences;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.dog.DogService;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class PreferencesServiceImpl implements PreferencesService {

    private final DogService dogService;
    private final UserService userService;


    public PreferencesServiceImpl(DogService dogService, UserService userService) {
        this.dogService = dogService;
        this.userService = userService;
    }

    @Override
    public UserPreferences getUserPreferences() {
        User user = userService.getCurrentUser();
        if (user.getPreferences() == null) {
            user.setPreferences(new UserPreferences());
            userService.save(user);
        }

        log.info("Loaded preferences: {}", user.getPreferences());
        return user.getPreferences();
    }

    @Override
    public DogPreferences getDogPreferences(Long dogId) {
        Dog dog = dogService.getDogById(dogId);
        return dog.getPreferences();
    }

    @Override
    public void updateUserPreferences(UserPreferences prefs) {
        User user = userService.getCurrentUser();
        user.setPreferences(prefs);
        userService.save(user);
        log.info("Saved preferences: {}", prefs);
    }

    @Override
    public void updateDogPreferences(Long dogId, DogPreferences prefs) {
        Dog dog = dogService.getDogById(dogId);
        dog.setPreferences(prefs);
        dogService.save(dog);
    }


}
