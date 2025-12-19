package be.kdg.integration3.pawth.repository.subscriptions;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    @EntityGraph(attributePaths = {"users", "tier"})
    List<Subscription> findByIsPaidFalseOrderByStartedOnDesc();

    Subscription findById(long id);

    @Modifying
    @Query(value="UPDATE vw_subscription " +
            "SET is_paid = TRUE WHERE id = :id", nativeQuery=true)
    void modifyStatus(@Param("id") Long id);
}
