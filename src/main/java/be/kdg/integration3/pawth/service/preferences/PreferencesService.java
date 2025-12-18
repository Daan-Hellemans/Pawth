package be.kdg.integration3.pawth.service.preferences;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;

public interface PreferencesService {
    void updateUserPreferences(UserPreferences updatedPrefs);
    UserPreferences getUserPreferences();
    void updateDogPreferences(Long dogId, DogPreferences updatedPrefs);
    DogPreferences getDogPreferences(Long dogId);
}
