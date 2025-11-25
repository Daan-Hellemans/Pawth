package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
import be.kdg.integration3.pawth.domain.WeatherDistanceDTO;
import be.kdg.integration3.pawth.domain.WeekDistanceComparisonDto;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
    List<DailyDistanceDto> findDailyDistances(Long userId, LocalDate startDate, LocalDate endDate);

    @Query(value="SELECT MIN(wr.started_at) FROM walked_route wr WHERE wr.user_id = :userId", nativeQuery = true)
    Timestamp findMinWalkStartedAt(Long userId);

    @Query(value="SELECT MAX(wr.started_at) FROM walked_route wr WHERE wr.user_id = :userId", nativeQuery = true)
    Timestamp findMaxWalkStartedAt(Long userId);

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
    List<WeatherDistanceDTO> findWeatherDistances(Long userId);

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
    List<WeekDistanceComparisonDto> getDistanceParkVsStreet(Long userId);
}
