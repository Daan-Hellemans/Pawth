package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.GeneratedRoute;
import be.kdg.integration3.pawth.domain.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;

public interface RouteGenerationStrategy {
    GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService service);
}