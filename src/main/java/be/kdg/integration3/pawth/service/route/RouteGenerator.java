package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;

public interface RouteGenerator {
    GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator);
}
