package be.kdg.integration3.pawth.repository.subscriptions;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TierRepository extends JpaRepository<Tier, Long> {
    long DEFAULT_TIER_ID = 1L;
    List<Tier> findByIsActiveTrue();
    List<Tier> findAll();
}
