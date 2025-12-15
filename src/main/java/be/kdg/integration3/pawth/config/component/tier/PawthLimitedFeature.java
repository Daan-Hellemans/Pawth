package be.kdg.integration3.pawth.config.component.tier;

import java.lang.annotation.*;

/** Put this annotation on any controller end-point that has a daily call limit, as per the {@code Tier} */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
public @interface PawthLimitedFeature {

    /** Name of the feature/limit name */
    String value();

    /** Custom cache's name */
    String cacheName();

}