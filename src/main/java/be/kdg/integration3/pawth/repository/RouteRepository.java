package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface RouteRepository extends JpaRepository<WalkedRoute, Integer> {
    List<WalkedRoute> findByUser_Id(Integer userId);
}
