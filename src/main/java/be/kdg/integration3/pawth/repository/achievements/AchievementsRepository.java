package be.kdg.integration3.pawth.repository.achievements;

import be.kdg.integration3.pawth.domain.badge.Achievement;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface AchievementsRepository extends JpaRepository<Achievement, Long> {
    Optional<Achievement> findByPeriod(YearMonth period);

    @Query(value = "SELECT * FROM vw_achievement_badge a WHERE LEFT(a.period,4) = :year", nativeQuery = true)
    List<Achievement> findAllByPeriodYear(@Param("year") String year);}
