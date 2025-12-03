package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.user.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    Optional<User> findByName(String name);
    boolean existsByUsername(String username);
    boolean existsByEmail(String email);
    @Query("""
        SELECT u FROM User u
        LEFT JOIN FETCH u.weatherStation ws
        LEFT JOIN FETCH ws.records
        WHERE u.username = :username
    """)
    Optional<User> findUserWithWeatherAndRecords(@Param("username") String username);

    @Modifying
    @Query(value= """
    UPDATE vw_user_profile
    SET subscription_id = :subscription_id
    WHERE id = :id
""", nativeQuery=true)
    void setSubscriptionForUser(@Param("id") Long userId, @Param("subscription_id") Long subscriptionId);
}
