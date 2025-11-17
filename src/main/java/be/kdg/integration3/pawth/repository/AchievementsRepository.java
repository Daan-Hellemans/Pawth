package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.Achievements;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface AchievementsRepository extends JpaRepository<Achievements, Integer> {

    @Query("SELECT a FROM Achievements a " +
            "JOIN UserAchievements ua ON ua.achievement = a " +
            "WHERE ua.user.id = :userId")
    List<Achievements> findUnlockedAchievementsForUser(@Param("userId") Integer userId);
}

