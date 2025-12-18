package be.kdg.integration3.pawth.service.subscriptions;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.subscriptions.SubscriptionRepository;
import be.kdg.integration3.pawth.repository.subscriptions.TierRepository;
import be.kdg.integration3.pawth.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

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

    @Override
    @Transactional
    public void requestSubscription(Long userId, Long tierId) {
        Subscription subscription = new Subscription();
        subscription.setTier(tierRepository.findById(tierId)
                .orElse(tierRepository.findById(1L).orElse(null)));
        subscription.setDuration(Duration.ofDays(30));
        subscription.setStartedOn(LocalDateTime.now());
        subscription.setPaid(false);

        User user = userRepository.findById(userId).get();
        subscription.setUsers(List.of(user));
        Subscription saved = subscriptionRepository.save(subscription);
        userRepository.setSubscriptionForUser(userId, saved.getId());
    }

    @Override
    public List<Subscription> findIsPaidFalse() {
        return subscriptionRepository.findByIsPaidFalseOrderByStartedOnDesc();
    }

    @Override
    public Subscription findById(Long id) {
        return subscriptionRepository.findById(id).orElseThrow(() -> new IllegalArgumentException("Subscription not found"));
    }

    @Override
    @Transactional
    public void modifyStatus(Subscription subscription) {
        subscriptionRepository.modifyStatus(subscription.getId());
    }

    @Transactional
    public void deleteSubscription(Long id) {
        subscriptionRepository.deleteById(id);
    }

    @Override
    @Transactional
    public void cancelSubscription(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Tier defaultTier = tierRepository.findById(1L)
                .orElseThrow(() -> new IllegalArgumentException("Default tier not found"));
        Subscription subscription = new Subscription();
        subscription.setTier(defaultTier);
        subscription.setDuration(Duration.ofDays(30));
        subscription.setStartedOn(LocalDateTime.now());
        subscription.setPaid(false);
        subscription.setUsers(List.of(user));
        Subscription saved = subscriptionRepository.save(subscription);
        userRepository.setSubscriptionForUser(userId, saved.getId());
    }
    @Override
    public Subscription getCurrentSubscription(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found: " + userId));
        Subscription subscription = user.getSubscription();
        if (subscription == null) {
            Tier defaultTier = tierRepository.findById(1L)
                    .orElseThrow(() -> new IllegalArgumentException("Default tier not found"));
            subscription = new Subscription();
            subscription.setTier(defaultTier);
            subscription.setDuration(Duration.ofDays(30));
            subscription.setStartedOn(LocalDateTime.now());
            subscription.setPaid(false);
            subscription.setUsers(List.of(user));
        }
        return subscription;
    }


}
