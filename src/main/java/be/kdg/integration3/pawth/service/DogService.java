package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.dog.Dog;

import java.util.List;

public interface DogService {
    Dog getDog(Long id);
    List<Dog> getDogsForUser(Long userId);
    void save(Dog dog);
}

