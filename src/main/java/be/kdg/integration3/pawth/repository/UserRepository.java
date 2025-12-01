package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.projection.LeaderboardEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);

    @Query("""
                SELECT u FROM User u
                LEFT JOIN FETCH u.weatherStation ws
                LEFT JOIN FETCH ws.records
                WHERE u.username = :username
            """)
    Optional<User> findUserWithWeatherAndRecords(@Param("username") String username);

    @Query(value = """
            SELECT 
                up.name AS name,
                CAST(COUNT(wr.id) AS INTEGER) AS totalWalks,
                CAST(ROUND(SUM(
                    CASE
                        WHEN wr.started_at >= date_trunc('week', now())
                         AND wr.started_at <  date_trunc('week', now()) + interval '1 week'
                        THEN s.distance
                        ELSE 0
                    END
                )) AS INTEGER) AS points
            FROM vw_user_profile up
            LEFT JOIN vw_walked_route wr ON up.id = wr.user_id
            LEFT JOIN vw_leg l ON wr.id = l.route_id
            LEFT JOIN vw_step s ON l.id = s.leg_id
            GROUP BY up.id, up.name
            ORDER BY points DESC, totalWalks DESC
            """, nativeQuery = true)
    List<LeaderboardEntry> fetchLeaderboard();

}
