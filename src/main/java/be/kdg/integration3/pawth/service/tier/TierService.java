package be.kdg.integration3.pawth.service.tier;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.presentation.viewmodel.TierForm;

import java.util.List;

public interface TierService {
    Long createTier(TierForm tierForm);
    void updateTier(Long id, TierForm tierForm);
    void deleteTier(Long id);
    List<Tier> getAllTiers();
    List<Tier> getActiveTiers();
    Tier getTierById(Long id);
    TierForm getTierAsForm(Long id);
    Tier getCurrentTier();
}
