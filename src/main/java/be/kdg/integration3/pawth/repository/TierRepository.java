package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TierRepository extends JpaRepository<Tier, Long> {
    List<Tier> findByIsActiveTrue();
    List<Tier> findAll();
}
