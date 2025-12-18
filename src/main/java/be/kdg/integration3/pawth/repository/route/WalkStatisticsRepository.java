package be.kdg.integration3.pawth.repository.route;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.dtos.*;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface WalkStatisticsRepository extends JpaRepository<WalkedRoute, Integer> {
    @Query(value="""
        SELECT wr.user_id AS user_id, DATE(wr.started_at) AS walk_date, SUM(s.distance) AS total_distance_m
        FROM walked_route wr
        JOIN leg l   ON l.route_id = wr.id
        JOIN step s  ON s.leg_id   = l.id
        WHERE wr.user_id = :userId
        AND wr.started_at >= :startDate
        AND wr.started_at <= :endDate
        GROUP BY wr.user_id, DATE(wr.started_at)
        ORDER BY walk_date;""", nativeQuery = true)
    List<DailyDistanceDTO> findDailyDistances(@Param("userId") Long userId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    @Query(value="SELECT MIN(wr.started_at) FROM walked_route wr WHERE wr.user_id = :userId", nativeQuery = true)
    Timestamp findMinWalkStartedAt(@Param("userId") Long userId);

    @Query(value="SELECT MAX(wr.started_at) FROM walked_route wr WHERE wr.user_id = :userId", nativeQuery = true)
    Timestamp findMaxWalkStartedAt(@Param("userId") Long userId);

    @Query(value = """
    SELECT DATE(wr.started_at) AS day,
                        CAST(SUM(s.distance) AS DOUBLE PRECISION) AS total_distance_m,
                        CAST(MAX(wr_weather.temperature) AS DOUBLE PRECISION) AS temperature_c,
                        CAST(MAX(wr_weather.humidity) AS DOUBLE PRECISION) AS humidity_pct
                 FROM walked_route wr
                          JOIN leg l ON l.route_id = wr.id
                          JOIN step s ON s.leg_id = l.id
                          LEFT JOIN vw_weather_record wr_weather ON DATE(wr_weather.measured_at) = DATE(wr.started_at)
                 WHERE wr.user_id = :userId AND temperature IS NOT NULL AND humidity IS NOT NULL
                 GROUP BY DATE(wr.started_at)
                 ORDER BY day;
""", nativeQuery = true)
    List<WeatherDistanceDTO> findWeatherDistances(@Param("userId") Long userId);

    @Query(value = """
   SELECT
       EXTRACT(WEEK FROM wr.started_at) AS week,
       SUM(CASE WHEN s.type = 'PARK' THEN s.distance ELSE 0 END) AS park_distance,
       SUM(CASE WHEN s.type = 'ROAD' THEN s.distance ELSE 0 END) AS street_distance
   FROM walked_route wr
   JOIN leg l ON l.route_id = wr.id
   JOIN step s ON s.leg_id = l.id
   WHERE wr.user_id = :userId
   GROUP BY week
   ORDER BY week;
""", nativeQuery = true)
    List<WeekDistanceComparisonDTO> getDistanceParkVsStreet(@Param("userId") Long userId);

    @Query(value = """
    SELECT EXTRACT(YEAR FROM wr.started_at) AS year,
           EXTRACT(WEEK FROM wr.started_at) AS week,
           SUM(s.distance) AS total_distance_m,
           COUNT(DISTINCT wr.id) AS walks,
           SUM(wr.duration / 60) AS total_minutes,
           dp.goal_type AS goalType,
           dp.weekly_goal AS goal
    FROM vw_dog_profile dp
            JOIN vw_walked_dogs wd ON dp.id = wd.dog_id
            JOIN walked_route wr ON wd.walk_id = wr.id
            JOIN leg l ON l.route_id = wr.id
            JOIN step s ON s.leg_id = l.id
    WHERE dp.id = :dogId
    GROUP BY year,week, goalType, goal
    ORDER BY year, week, goalType, goal;
""", nativeQuery = true)
    List<WeeklyGoalProgressDTO> getWeeklyGoalProgress(@Param("dogId") Long dogId);

    @Query(value= """
    SELECT *
    FROM vw_dog_profile
    WHERE user_id = :userID;
""", nativeQuery = true)
    List<Dog> getDogs(@Param("userID") Long userID);

    @Query(value= """
SELECT
    wr.conditions AS condition,
    COUNT(*) AS count
FROM walked_route wr
WHERE wr.user_id = :userId
GROUP BY wr.conditions;
""", nativeQuery = true)
    List<WalkConditionCountDTO> getConditionCounts(@Param("userId") Long userId);

    Long user(User user);
}
