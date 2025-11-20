package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.GeneratedRoute;
import be.kdg.integration3.pawth.domain.Point;

public interface RouteGenerationService {
    GeneratedRoute generateRoute(Point start, Point finish);
    GeneratedRoute generateRoute(Point start, int targetDistance);
}