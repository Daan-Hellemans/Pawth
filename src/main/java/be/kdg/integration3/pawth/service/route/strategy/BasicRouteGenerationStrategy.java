package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import org.springframework.stereotype.Component;

@Component("basicRouteStrategy")
public class BasicRouteGenerationStrategy implements RouteGenerationStrategy {

    private final static int R = 6_371_000; // Earth's radius
    private final static int MIN_DIST_ERR = 50;
    private final static double MIN_DIST_PCT = .15;
    private final static int ATTEMPTS = 10;

    // CHANGED: protected so subclasses can reuse it
    protected Point movePoint(Point start, double dist, double degree) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lon1 = Math.toRadians(start.getLongitude());

        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(dist / R)
                + Math.cos(lat1) * Math.sin(dist / R) * Math.cos(degree));
        double lon2 = lon1 + Math.atan2(Math.sin(degree) * Math.sin(dist / R) * Math.cos(lat1),
                Math.cos(dist / R) - Math.sin(lat1) * Math.sin(lat2));

        return new Point(Math.toDegrees(lat2), Math.toDegrees(lon2));
    }

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator,
                                   UserPreferences userPrefs, DogPreferences dogPrefs) {

        GeneratedRoute route, bestRoute = null;

        int tolerance = (int) Math.min(MIN_DIST_ERR, targetDistance * MIN_DIST_PCT);
        double lowestDifference = Double.MAX_VALUE;
        double currentDistance = targetDistance / 2.0;

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Point finish = movePoint(start, currentDistance, Math.random() * 2 * Math.PI);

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
