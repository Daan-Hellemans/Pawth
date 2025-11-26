package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.DogPreferencesForm;
import be.kdg.integration3.pawth.presentation.viewmodel.FullDogForm;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DogService {
    Long addDog(DogForm dog, MultipartFile customAvatar);
    void updateDog(Long dogId, FullDogForm updatedDog);
    void removeDog(Long dogId);
    Dog getDogById(Long dogId);
    List<Dog> getCurrentUsersDogs();
    List<String> getAvatarUrls();
    void addPreferences(Long dogId, DogPreferencesForm form);
    FullDogForm getDogByIdWithPreferencesAsForm(Long id);
    void updateDogAvatar(Long id, String avatarUrl, MultipartFile customAvatar);
    void map(FullDogForm form, Dog dog, DogPreferences preferences);
    void map(Dog dog, DogPreferences preferences, FullDogForm form);
    Dog getDog(Long id);
    List<Dog> getDogsForUser(Long userId);
    void save(Dog dog);
}
