package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.UserAchievements;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserAchievementsRepository extends JpaRepository<UserAchievements, Integer> {

    boolean existsByUserIdAndAchievementId(Integer userId, Integer achievementId);
}
