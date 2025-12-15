package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.util.GeoUtils;
import org.springframework.stereotype.Component;

@Component
public class BaseRouteGenerator implements RouteGenerator {

    private static final int MIN_DIST_ERR = 50;
    private static final double MIN_DIST_PCT = .15;
    private static final int ATTEMPTS = 6;

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator) {
        GeneratedRoute route, bestRoute = null;

        int tolerance = (int) Math.min(MIN_DIST_ERR, targetDistance * MIN_DIST_PCT);
        double lowestDifference = Double.MAX_VALUE;
        double currentDistance = targetDistance / 2.0;

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Point finish = GeoUtils.movePoint(start, currentDistance, Math.random() * 2 * Math.PI);

            route = generator.generateRoute(start, finish);
            if (route == null) continue;

            double difference = Math.abs(route.getDistance() - targetDistance);
            if (difference <= tolerance) return route;

            if (difference < lowestDifference) {
                lowestDifference = difference;
                bestRoute = route;
            }

            if (route.getDistance() > targetDistance) {
                currentDistance *= 1 - MIN_DIST_PCT * 2;
            } else {
                currentDistance *= 1 + MIN_DIST_PCT * 2;
            }
        }

        return bestRoute;
    }
}
