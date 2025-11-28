package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;

public interface RouteGenerationStrategy {
    GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator, UserPreferences userPrefs, DogPreferences dogPrefs);
}