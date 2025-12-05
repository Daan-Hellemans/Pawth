package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.projection.LeaderboardEntry;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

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
                SELECT MIN(up.name)                           AS name,
                       MIN(up.profile_picture)                AS profilePicture,
                       up.is_active                           AS isActive,
                       COALESCE(uwc.total_walks, 0)           AS totalWalks,
                       COALESCE(wwc.weekly_walks, 0)::INTEGER AS weeklyWalks,
                       COALESCE(SUM(CASE
                                        WHEN wd.started_at >= DATE_TRUNC('week', now())
                                            AND wd.started_at < DATE_TRUNC('week', now()) + INTERVAL '1 week'
                                            THEN wd.distance * COALESCE(wdc.dog_count, 0)
                                        ELSE 0
                           END), 0)::INTEGER                  AS points,
                       COALESCE(udc.dog_count, 0)             AS dogCount,
                       COALESCE(ubc.badge_count, 0)           AS badgeCount,
                       MIN(t.name)                            AS tierName
                FROM vw_user_profile up
                         LEFT JOIN vw_user_walk_count uwc ON up.id = uwc.user_id
                         LEFT JOIN vw_user_dog_count udc ON up.id = udc.user_id
                         LEFT JOIN vw_user_badge_count ubc ON up.id = ubc.user_id
                         LEFT JOIN vw_walk_distance wd ON up.id = wd.user_id
                         LEFT JOIN vw_walk_dog_count wdc ON wd.walk_id = wdc.walk_id
                         LEFT JOIN vw_weekly_walk_count wwc ON up.id = wwc.user_id
                         LEFT JOIN vw_subscription sub ON up.subscription_id = sub.id
                    AND sub.started_on IS NOT NULL
                    AND (sub.started_on + sub.duration * INTERVAL '1 second') > NOW()
                         LEFT JOIN vw_tier t ON sub.tier_id = t.id
                WHERE (:q IS NULL OR LOWER(up.name) LIKE LOWER(CONCAT('%', :q, '%')))
                GROUP BY up.id, uwc.total_walks, wwc.weekly_walks, udc.dog_count, ubc.badge_count, t.name, up.is_active
                ORDER BY points DESC, totalWalks DESC, badgeCount DESC, dogCount DESC
            """, nativeQuery = true)
    Page<LeaderboardEntry> fetchLeaderboard(Pageable pageable, @Param("q") String q);

}
