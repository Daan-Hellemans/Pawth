package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.DailyDistanceDto;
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

}
