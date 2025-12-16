package be.kdg.integration3.pawth.repository;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface WalkedRouteRepository extends JpaRepository<WalkedRoute, Long> {

    @Query(
            value = "SELECT wr.id, ROUND(SUM(s.distance)::numeric, 2) AS total_distance_m, wr.duration/1000000000, " +
                    "ROUND((SUM(s.distance) / NULLIF(wr.duration/1000000000, 0))::numeric, 2) * 3.6 AS avg_speed_kmh " +
                    "FROM walked_route wr " +
                    "JOIN leg l ON l.route_id = wr.id " +
                    "JOIN step s ON s.leg_id = l.id " +
                    "WHERE wr.id = :walkId " +
                    "GROUP BY wr.id, wr.duration",
            nativeQuery = true
    )
    List<Object[]> getSummaryForWalk(@Param("walkId") Long walkId);



}
