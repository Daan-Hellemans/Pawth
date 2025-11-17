package be.kdg.integration3.pawth.domain.database;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<Route, Integer> {
    List<Route> findByUser_Id(Integer userId);
}
