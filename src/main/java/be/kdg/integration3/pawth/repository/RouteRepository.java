package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RouteRepository extends JpaRepository<WalkedRoute, Integer> {
    List<WalkedRoute> findByUser_Id(Integer userId);
    WalkedRoute save(WalkedRoute route);
}
