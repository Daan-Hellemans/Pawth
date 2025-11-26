package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.dog.Dog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DogRepository extends JpaRepository<Dog, Long> {
    Optional<Dog> findById(Long id);
    List<Dog> findByUserId(Long userId);
}
