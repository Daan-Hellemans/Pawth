package be.kdg.integration3.pawth.service.dog;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.presentation.viewmodel.DogForm;
import be.kdg.integration3.pawth.repository.DogRepository;
import be.kdg.integration3.pawth.service.UserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DogServiceImpl implements DogService {

    private final DogRepository dogRepository;
    private final UserService userService;

    public DogServiceImpl(DogRepository dogRepository, UserService userService) {
        this.dogRepository = dogRepository;
        this.userService = userService;
    }

    @Override
    @Transactional
    public void addDog(DogForm dogForm) {
        Dog dog = new Dog();
        dog.setName(dogForm.getName());
        // dog.setAvatarUrl("/images/dogs/43f932r23.png");
        dog.setBreed(dogForm.getBreed());
        dog.setWeight(dogForm.getWeight());
        dog.setSex(dogForm.getSex());
        dog.setBirthdate(dogForm.getBirthdate());
        dogRepository.save(dog);
    }

    @Override
    @Transactional
    public void updateDog(Long dogId, DogForm updatedDog) {
        Dog existingDog = dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));

        existingDog.setName(updatedDog.getName());
        // existingDog.setAvatarUrl(updatedDog.getAvatarUrl());
        existingDog.setBreed(updatedDog.getBreed());
        existingDog.setWeight(updatedDog.getWeight());
        existingDog.setSex(updatedDog.getSex());
        existingDog.setBirthdate(updatedDog.getBirthdate());
        // existingDog.setPreferences(updatedDog.getPreferences());
    }

    @Override
    @Transactional
    public void removeDog(Long dogId) {
        if (!dogRepository.existsById(dogId)) {
            throw new IllegalArgumentException("Dog not found with id: " + dogId);
        }
        dogRepository.deleteById(dogId);
    }

    @Override
    public Dog getDogById(Long dogId) {
        return dogRepository.findById(dogId)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found with id: " + dogId));
    }

    @Override
    @Transactional
    public List<Dog> getCurrentUsersDogs() {
        return List.copyOf(userService.getCurrentUser().getDogs());
    }

}
