package be.kdg.integration3.pawth.service.tier;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.viewmodel.TierForm;
import be.kdg.integration3.pawth.repository.subscriptions.TierRepository;
import be.kdg.integration3.pawth.service.users.UserService;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class TierServiceImpl implements TierService {

    private final UserService userService;
    private final TierRepository tierRepository;

    public TierServiceImpl(UserService userService, TierRepository tierRepository) {
        this.userService = userService;
        this.tierRepository = tierRepository;
    }

    @Override
    @Transactional
    public Long createTier(TierForm tierForm) {
        Tier tier = new Tier();
        map(tierForm, tier);
        Tier savedTier = tierRepository.save(tier);
        return savedTier.getId();
    }

    @SuppressWarnings("Duplicates")
    private void map(TierForm form, Tier tier) {
        tier.setName(form.getName());
        tier.setDescription(form.getDescription());
        tier.setPrice(form.getPrice());
        tier.setActive(form.isActive());
        tier.setAdsRequired(form.isAdsRequired());
        tier.setCanCustomize(form.isCanCustomize());
        tier.setSeesWeather(form.isSeesWeather());
        tier.setHasBadges(form.isHasBadges());
        tier.setHasDetails(form.isHasDetails());
        tier.setHasReminders(form.isHasReminders());
        tier.setMaxDogs(form.getMaxDogs());
        tier.setMaxRoutes(form.getMaxRoutes());
        tier.setMaxWalks(form.getMaxWalks());
    }

    @Override
    public List<Tier> getAllTiers() {
        return tierRepository.findAll();
    }

    @Override
    public List<Tier> getActiveTiers() {
        return tierRepository.findByIsActiveTrue();
    }

    @Override
    public Tier getTierById(Long id) {
        return tierRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Tier not found with id: " + id));
    }

    @Override
    @Transactional
    public void updateTier(Long id, TierForm tierForm) {
        Tier tier = getTierById(id);
        map(tierForm, tier);
        tierRepository.save(tier);
    }

    @Override
    @Transactional
    public void deleteTier(Long id) {
        Tier tier = getTierById(id);
        tierRepository.delete(tier);
    }

    @Override
    public TierForm getTierAsForm(Long id) {
        Tier tier = getTierById(id);
        TierForm form = new TierForm();
        map(tier, form);
        return form;
    }

    @Override
    @Transactional
    public Tier getCurrentTier() {
        User user = userService.getCurrentUser();
        Subscription sub = user.getSubscription();
        if (sub == null || !sub.isPaid()) return defaultTier();
        boolean active = LocalDateTime.now().isBefore(sub.getStartedOn().plus(sub.getDuration()));
        return active ? sub.getTier() : defaultTier();
    }

    private Tier defaultTier() {
        return tierRepository.findById(TierRepository.DEFAULT_TIER_ID).orElse(null);
    }

    @SuppressWarnings("Duplicates")
    private void map(Tier tier, TierForm form) {
        form.setName(tier.getName());
        form.setDescription(tier.getDescription());
        form.setPrice(tier.getPrice());
        form.setActive(tier.isActive());
        form.setAdsRequired(tier.isAdsRequired());
        form.setCanCustomize(tier.isCanCustomize());
        form.setSeesWeather(tier.isSeesWeather());
        form.setHasBadges(tier.isHasBadges());
        form.setHasDetails(tier.isHasDetails());
        form.setHasReminders(tier.isHasReminders());
        form.setMaxDogs(tier.getMaxDogs());
        form.setMaxRoutes(tier.getMaxRoutes());
        form.setMaxWalks(tier.getMaxWalks());
    }
}
