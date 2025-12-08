package be.kdg.integration3.pawth.config;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.service.tier.TierService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.util.concurrent.ThreadLocalRandom;

@ControllerAdvice(annotations = PawthTiersApplied.class)
@RequiredArgsConstructor
public class GlobalTierAdvice {

    private final TierService tierService;

    @ModelAttribute("currentTier")
    public Tier addCurrentTierToModel() {
        return tierService.getCurrentTier();
    }

    @ModelAttribute("adIndex")
    public int getRandomAdIndex() {
        return ThreadLocalRandom.current().nextInt(0, 5);
    }

}