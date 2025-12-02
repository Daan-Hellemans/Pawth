package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.subscription.Tier;

import java.util.List;

public interface SubscriptionService {
    List<Tier> findAll();
    void requestSubscription(Long userId, Long tierId);
}
