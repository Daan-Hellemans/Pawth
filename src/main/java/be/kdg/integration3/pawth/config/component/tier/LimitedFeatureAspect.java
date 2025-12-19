package be.kdg.integration3.pawth.config.component.tier;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.tier.TierService;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Before;
import java.lang.reflect.Method;

@Aspect
@Component
@RequiredArgsConstructor
public class LimitedFeatureAspect {

    private final UserService userService;
    private final TierService tierService;
    private final CacheManager cacheManager;

    @Before("@annotation(feature)")
    public void checkLimit(PawthLimitedFeature feature) {

        String fieldName = feature.value();
        String cacheName = feature.cacheName();

        User user = userService.getCurrentUser();
        Tier tier = tierService.getCurrentTier();

        Cache cache = cacheManager.getCache(cacheName);
        if (cache == null) return;

        Integer limit = readTierLimit(fieldName, tier);
        if (limit == null) return;

        Cache.ValueWrapper w = cache.get(user.getId());
        int count = (w != null && w.get() instanceof Integer i) ? i : 0;

        if (count >= limit) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Daily limit reached for " + fieldName
            );
        }

        cache.put(user.getId(), count + 1);
    }

    private Integer readTierLimit(String fieldName, Tier tier) {
        try {
            Method method = Tier.class.getMethod("get"
                    + Character.toUpperCase(fieldName.charAt(0))
                    + fieldName.substring(1));
            Object value = method.invoke(tier);
            if (value == null) return null;
            if (value instanceof Integer i) return i;
            throw new IllegalArgumentException();
        } catch (Exception e) {
            throw new IllegalArgumentException("Failed to read tier limit!", e);
        }
    }

}