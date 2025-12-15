package be.kdg.integration3.pawth.util;

import be.kdg.integration3.pawth.domain.route.generated.Point;

public class GeoUtils {
    private static final int EARTH_RADIUS_METERS = 6_371_000;

    private GeoUtils() {
    }

    /**
     * Calculates a new geographic point by moving from a start point
     * a given distance in a given direction.
     *
     * @param start The starting point
     * @param distanceMeters The distance to move in meters
     * @param bearingRadians The direction to move in radians
     * @return The new point after moving
     */
    public static Point movePoint(Point start, double distanceMeters, double bearingRadians) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lon1 = Math.toRadians(start.getLongitude());

        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(distanceMeters / EARTH_RADIUS_METERS)
                + Math.cos(lat1) * Math.sin(distanceMeters / EARTH_RADIUS_METERS) * Math.cos(bearingRadians));
        double lon2 = lon1 + Math.atan2(Math.sin(bearingRadians) * Math.sin(distanceMeters / EARTH_RADIUS_METERS) * Math.cos(lat1),
                Math.cos(distanceMeters / EARTH_RADIUS_METERS) - Math.sin(lat1) * Math.sin(lat2));

        return new Point(Math.toDegrees(lat2), Math.toDegrees(lon2));
    }
}
