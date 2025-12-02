package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.SubscriptionRepository;
import be.kdg.integration3.pawth.repository.TierRepository;
import be.kdg.integration3.pawth.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private TierRepository tierRepository;
    private SubscriptionRepository subscriptionRepository;
    private UserRepository userRepository;

    public SubscriptionServiceImpl(TierRepository tierRepository, SubscriptionRepository subscriptionRepository,
                                   UserRepository userRepository) {
        this.tierRepository = tierRepository;
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
    }

    @Override
    public List<Tier> findAll() {
        return tierRepository.findAll();
    }

    public void requestSubscription(Long userId, Long tierId) {
        Tier tier = tierRepository.findById(tierId).orElseThrow(() -> new IllegalArgumentException("Tier not found: " + tierId));

        Subscription subscription = new Subscription();
        subscription.setTier(tier);
        subscription.setDuration(Duration.ofDays(30)); // or your rule
        subscription.setStartedOn(LocalDateTime.now());
        subscription.setPaid(false);

        User user = userRepository.findById(userId).get();
        subscription.setUsers(List.of(user));

        subscriptionRepository.save(subscription);
    }
}
