package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteGenerator;

public class PreferencesDecorator extends RouteGeneratorDecorator {
    private final UserPreferences userPreferences;

    public PreferencesDecorator(RouteGenerator delegate, UserPreferences userPreferences) {
        super(delegate);
        this.userPreferences = userPreferences;
    }

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator) {
        GeneratedRoute route = delegate.generate(start, targetDistance, generator);

        if (userPreferences != null && Boolean.TRUE.equals(userPreferences.getLitRoutesPreferred())) {
            // prioritise lit routes
        }

        return route;
    }
}
