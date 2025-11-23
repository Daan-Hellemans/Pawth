package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface DogService {
    void addDog(DogForm dog, MultipartFile customAvatar);
    void updateDog(Long dogId, DogForm updatedDog);
    void removeDog(Long dogId);
    Dog getDogById(Long dogId);
    List<Dog> getCurrentUsersDogs();
    List<String> getAvatarUrls();
}
