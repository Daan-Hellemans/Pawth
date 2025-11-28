package be.kdg.integration3.pawth.repository.achievements;

import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EarnedBadgeRepository extends JpaRepository<EarnedBadge, Long> {
    boolean existsByUserIdAndBadgeId(Long userId, Long badgeId);
    List<EarnedBadge> findAllByUserId(Long userId);

}
