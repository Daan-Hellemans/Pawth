package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.Route;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface WalkRepository extends JpaRepository<Route, Integer> {
    long countByUserId(Integer userId);
    List<Route> findByUserId(Integer userId);

}

