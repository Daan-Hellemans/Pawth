package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.repository.TierRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class TierServiceImpl implements TierService {
    private TierRepository repository;

    public TierServiceImpl(TierRepository repository) {
        this.repository = repository;
    }

    @Override
    public List<Tier> findAll() {
        return repository.findAll();
    }
}
