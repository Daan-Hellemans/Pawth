package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Tier, Long> {
    List<Tier> findAll();
}
