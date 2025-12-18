package be.kdg.integration3.pawth.service.dog;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.DogPreferencesForm;
import be.kdg.integration3.pawth.presentation.viewmodel.dogs.FullDogForm;
import be.kdg.integration3.pawth.presentation.viewmodel.WeeklyProgressViewModel;
import org.springframework.web.multipart.MultipartFile;
import java.util.List;

public interface DogService {

    double AVERAGE_SPEED = (double) DogPreferences.DEFAULT_GOAL / 420;
    int BASE_DISTANCE = DogPreferences.DEFAULT_GOAL / 49;
    int DEFAULT_DISTANCE = DogPreferences.DEFAULT_GOAL / 21;

    Long addDog(DogForm dog, MultipartFile customAvatar);
    void updateDog(Long dogId, FullDogForm updatedDog);
    void removeDog(Long dogId);
    Dog getDogById(Long dogId);
    List<Dog> getCurrentUsersDogs();
    List<Dog> getCurrentUsersDogsSorted();
    List<String> getAvatarUrls();
    void addPreferences(Long dogId, DogPreferencesForm form);
    FullDogForm getDogByIdWithPreferencesAsForm(Long id);
    void updateDogAvatar(Long id, String avatarUrl, MultipartFile customAvatar);
    void map(FullDogForm form, Dog dog, DogPreferences preferences);
    void map(Dog dog, DogPreferences preferences, FullDogForm form);
    void save(Dog dog);
    WeeklyProgressViewModel getWeeklyProgressForUser(Long id);
    Long getOwnerIdByDogId(Long dogId);
    int getWalkDistanceFor(Dog dog);

}
