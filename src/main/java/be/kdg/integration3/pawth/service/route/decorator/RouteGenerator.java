package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;

public interface RouteGenerator {
    GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator);
}
