package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.dog.Dog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DogRepository extends JpaRepository<Dog, Long> {

}
