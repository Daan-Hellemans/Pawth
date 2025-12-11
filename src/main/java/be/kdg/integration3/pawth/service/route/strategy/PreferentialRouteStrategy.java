package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.impl.OsmDataService;
import org.springframework.stereotype.Component;

import java.util.List;

@Component("preferentialRouteStrategy")
public class PreferentialRouteStrategy extends BasicRouteGenerationStrategy implements RouteGenerationStrategy {

    private final OsmDataService osm;

    public PreferentialRouteStrategy(OsmDataService osm) {
        this.osm = osm;
    }

    @Override
    public GeneratedRoute generate(Point start,
                                   int targetDistance,
                                   RouteGenerationService generator,
                                   UserPreferences userPrefs,
                                   DogPreferences dogPrefs) {

        int adjustedDistance = targetDistance;

        if (dogPrefs != null && dogPrefs.getMaxDistance() != null) {
            adjustedDistance = Math.min(adjustedDistance, dogPrefs.getMaxDistance());
        }

        boolean preferPark =
                dogPrefs != null &&
                        "park".equalsIgnoreCase(String.valueOf(dogPrefs.getRouteStyle()));

        if (preferPark) {
            System.out.println("PreferentialStrategy: directing route INTO a park");

            Point nearestParkPoint = findNearestParkPoint(start);

            return generator.generateRoute(start, nearestParkPoint);
        }
        return super.generate(start, adjustedDistance, generator, userPrefs, dogPrefs);
    }

    private Point findNearestParkPoint(Point start) {
        List<Long> parkWays = osm.getParkWays();

        double minDist = Double.MAX_VALUE;
        Point closest = start;

        for (Long wayId : parkWays) {
            List<Long> nodeIds = osm.getWayNodes().get(wayId);
            if (nodeIds == null) continue;

            for (Long node : nodeIds) {
                double lat = osm.getNodeLat(node);
                double lon = osm.getNodeLon(node);

                double dist = haversine(start.getLatitude(), start.getLongitude(), lat, lon);
                if (dist < minDist) {
                    minDist = dist;
                    closest = new Point(lat, lon);
                }
            }
        }

        return closest;
    }


    private double haversine(double lat1, double lon1, double lat2, double lon2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLon = Math.toRadians(lon2 - lon1);
        double a =
                Math.sin(dLat / 2) * Math.sin(dLat / 2) +
                        Math.cos(Math.toRadians(lat1)) *
                                Math.cos(Math.toRadians(lat2)) *
                                Math.sin(dLon / 2) *
                                Math.sin(dLon / 2);
        return 6371e3 * 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a)); // meters
    }
}
