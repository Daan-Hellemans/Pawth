package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.preferences.GoalType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DogRepository extends JpaRepository<Dog, Long> {

    @Query(value = """
                SELECT d.id, d.preferences.weeklyGoal
                FROM Dog d
                WHERE d.user.id = :userId
                AND d.preferences.goalType = :goalType
            """)
    List<Object[]> findDogIdAndTargetByUserAndType(@Param("userId") Long userId, @Param("goalType") GoalType goalType);

    @Query(value = """
            SELECT wd.dog_id, COALESCE(SUM(s.distance),0) as achieved
            FROM vw_walked_dogs wd
              JOIN vw_walked_route wr ON wr.id = wd.walk_id
              JOIN vw_leg l ON l.route_id = wr.id
              JOIN vw_step s ON s.leg_id = l.id
            WHERE wd.dog_id IN (:dogIds)
              AND wr.started_at >= date_trunc('week', now())
              AND wr.started_at <  date_trunc('week', now()) + interval '7 days'
            GROUP BY wd.dog_id
            """, nativeQuery = true)
    List<Object[]> sumDistanceByDogIds(@Param("dogIds") List<Long> dogIds);

    @Query(value = """
            SELECT wd.dog_id, COUNT(DISTINCT wd.walk_id) as times_count
            FROM vw_walked_dogs wd
              JOIN vw_walked_route wr ON wr.id = wd.walk_id
            WHERE wd.dog_id IN (:dogIds)
              AND wr.started_at >= date_trunc('week', now())
              AND wr.started_at <  date_trunc('week', now()) + interval '7 days'
            GROUP BY wd.dog_id
            """, nativeQuery = true)
    List<Object[]> countWalksByDogIds(@Param("dogIds") List<Long> dogIds);

    @Query(value = """
            SELECT wd.dog_id, COALESCE(SUM(wr.duration) / 60.0, 0) AS achieved_duration
            FROM vw_walked_dogs wd
              JOIN vw_walked_route wr ON wr.id = wd.walk_id
            WHERE wd.dog_id IN (:dogIds)
              AND wr.started_at >= date_trunc('week', now())
              AND wr.started_at <  date_trunc('week', now()) + interval '7 days'
            GROUP BY wd.dog_id
            """, nativeQuery = true)
    List<Object[]> sumDurationByDogIds(@Param("dogIds") List<Long> dogIds);

    @Query(value = "SELECT d.user_id FROM vw_dog_profile d WHERE d.id = :id", nativeQuery = true)
    Long findOwnerIdById(@Param("id") Long id);
}
