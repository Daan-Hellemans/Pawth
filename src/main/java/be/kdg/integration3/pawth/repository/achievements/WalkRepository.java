package be.kdg.integration3.pawth.repository.achievements;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WalkRepository extends JpaRepository<WalkedRoute, Long> {
    List<WalkedRoute> findByUserId(Long userId);
    long countByUserId(Long userId);

}
