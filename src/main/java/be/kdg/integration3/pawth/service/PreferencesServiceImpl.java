package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;

import org.springframework.stereotype.Service;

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
        //TODO: remove
        System.out.println("Loaded prefs: " + user.getPreferences());
        return user.getPreferences();
    }

    @Override
    public DogPreferences getDogPreferences(Long dogId) {
        Dog dog = dogService.getDog(dogId);
        return dog.getPreferences();
    }

    @Override
    public void updateUserPreferences(UserPreferences prefs) {
        User user = userService.getCurrentUser();
        user.setPreferences(prefs);
        userService.save(user);
        // TEMP DEBUG
        System.out.println("Saved prefs: " + prefs);
    }

    @Override
    public void updateDogPreferences(Long dogId, DogPreferences prefs) {
        Dog dog = dogService.getDog(dogId);
        dog.setPreferences(prefs);
        dogService.save(dog);
    }




}
