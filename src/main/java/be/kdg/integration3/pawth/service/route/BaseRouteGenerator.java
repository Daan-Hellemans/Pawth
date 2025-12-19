package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.exceptions.RouteGenerationException;
import be.kdg.integration3.pawth.util.GeoUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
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

            try {
                route = generator.generateRoute(start, finish);
                if (route == null) continue;

                double difference = Math.abs(route.getDistance() - targetDistance);
                if (difference <= tolerance) {
                    log.debug("Found suitable route on attempt {} with distance {}m (target: {}m)",
                             attempt + 1, route.getDistance(), targetDistance);
                    return route;
                }

                if (difference < lowestDifference) {
                    lowestDifference = difference;
                    bestRoute = route;
                }

                if (route.getDistance() > targetDistance) {
                    currentDistance *= 1 - MIN_DIST_PCT * 2;
                } else {
                    currentDistance *= 1 + MIN_DIST_PCT * 2;
                }
            } catch (Exception e) {
                log.warn("Attempt {} failed: {}", attempt + 1, e.getMessage());
            }
        }

        if (bestRoute == null) {
            log.error("Failed to generate route after {} attempts", ATTEMPTS);
            throw new RouteGenerationException("Unable to generate a suitable route. Please try a different location or distance.");
        }

        log.info("Returning best route with distance {}m (target: {}m, difference: {}m)",
                 bestRoute.getDistance(), targetDistance, lowestDifference);
        return bestRoute;
    }
}
