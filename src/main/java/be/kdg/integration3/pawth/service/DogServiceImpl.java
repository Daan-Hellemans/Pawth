package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.repository.DogRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DogServiceImpl implements DogService{
    DogRepository dogRepository;

    public DogServiceImpl(DogRepository dogRepository) {
        this.dogRepository = dogRepository;
    }

    @Override
    public Dog getDog(Long id) {
        return dogRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Dog not found"));
    }

    @Override
    public List<Dog> getDogsForUser(Long userId) {
        return dogRepository.findByUserId(userId);
    }

    @Override
    public void save(Dog dog) {
        dogRepository.save(dog);
    }
}
