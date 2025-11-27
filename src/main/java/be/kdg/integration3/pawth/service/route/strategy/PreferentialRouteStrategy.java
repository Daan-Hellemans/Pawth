package be.kdg.integration3.pawth.service.route.strategy;


import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import org.springframework.stereotype.Component;

@Component("preferentialRouteStrategy")
public class PreferentialRouteStrategy extends BasicRouteGenerationStrategy implements RouteGenerationStrategy  {

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator, UserPreferences userPrefs, DogPreferences dogPrefs) {

        int adjustedDistance = targetDistance;

        if (dogPrefs != null && dogPrefs.getMaxDistance() != null) {
            adjustedDistance = Math.min(adjustedDistance, dogPrefs.getMaxDistance());
        }

        if (dogPrefs != null && dogPrefs.getMaxDuration() != null) {
            //TODO: maximum duration (time) x
        }

        if (dogPrefs != null && dogPrefs.getRouteStyle() != null) {
            //TODO: consider style of route (park vs street) V
        }

        if (userPrefs != null && Boolean.TRUE.equals(userPrefs.getLitRoutesPreferred())) {
            //TODO: prioritise lit routes V
        }

        return super.generate(start, adjustedDistance, generator, userPrefs, dogPrefs);
    }
}
