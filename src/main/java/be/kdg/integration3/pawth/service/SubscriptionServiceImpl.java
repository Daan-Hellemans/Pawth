package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.repository.SubscriptionRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private SubscriptionRepository subscriptionRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository) {
        this.subscriptionRepository = subscriptionRepository;
    }

    @Override
    public List<Tier> findAll() {
        return subscriptionRepository.findAll();
    }
}
