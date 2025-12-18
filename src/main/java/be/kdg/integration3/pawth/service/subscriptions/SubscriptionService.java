package be.kdg.integration3.pawth.service.subscriptions;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import java.util.List;

public interface SubscriptionService {
    List<Tier> findAll();
    void requestSubscription(Long userId, Long tierId);
    List<Subscription> findIsPaidFalse();
    Subscription findById(Long id);
    void modifyStatus(Subscription subscription);
    void cancelSubscription(Long userId);
    Subscription getCurrentSubscription(Long userId);

}
