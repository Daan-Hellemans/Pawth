package be.kdg.integration3.pawth.config.component.tier;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.exceptions.UserNotFoundException;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.tier.TierService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice(annotations = PawthTiersApplied.class)
@RequiredArgsConstructor
public class GlobalTierAdvice {

    private final TierService tierService;
    private final UserService userService;
    private final CacheManager cacheManager;

    @ModelAttribute("currentTier")
    public Tier addCurrentTierToModel() {
        return tierService.getCurrentTier();
    }

    @ModelAttribute("routesLeft")
    public Integer getRoutesLeft() {
        Tier tier = tierService.getCurrentTier();
        return calculateRemaining("dailyRouteGenerations", tier.getMaxRoutes());
    }

    @ModelAttribute("walksLeft")
    public Integer getWalksLeft() {
        Tier tier = tierService.getCurrentTier();
        return calculateRemaining("dailyWalkGenerations", tier.getMaxWalks());
    }

    private Integer calculateRemaining(String cacheName, Integer tierLimit) {
        if (tierLimit == null) return null;

        Cache cache = cacheManager.getCache(cacheName);
        if (cache == null) return tierLimit;

        try {
            User user = userService.getCurrentUser();
            Cache.ValueWrapper wrapper = cache.get(user.getId());
            int count = (wrapper != null && wrapper.get() instanceof Integer i) ? i : 0;

            return Math.max(tierLimit - count, 0);
        } catch (UserNotFoundException e) {
            return tierLimit;
        }
    }

}