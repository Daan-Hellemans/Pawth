package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.Point;
import be.kdg.integration3.pawth.domain.GeneratedRoute;
import be.kdg.integration3.pawth.domain.database.Route;
import be.kdg.integration3.pawth.repository.RouteRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.thymeleaf.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
public class RouteServiceImpl implements RouteService {

    private final static int R = 6_371_000; // Earth's radius
    private final static int MIN_DIST_ERR = 50;
    private final static double MIN_DIST_PCT = .15;
    private final static int ATTEMPTS = 10;
    private RouteRepository routeRepository;

    @Value("${osrm.url}")
    private String osrmUrl;

    public RouteServiceImpl(RouteRepository routeRepository) {
        this.routeRepository = routeRepository;
    }

    private String fetchRoute(Point start, Point finish) {
        RestTemplate restTemplate = new RestTemplate();
        String url = String.format(Locale.US,
                "%s/route/v1/foot/%f,%f;%f,%f?%s",
                osrmUrl,
                start.getLongitude(),
                start.getLatitude(),
                finish.getLongitude(),
                finish.getLatitude(),
                "steps=true&overview=full&geometries=geojson"
        );
        return restTemplate.getForObject(url, String.class);
    }

    private List<Point> parseRoute(String json) throws JsonProcessingException {
        List<Point> points = new ArrayList<>();

        JsonNode root = new ObjectMapper().readTree(json);
        JsonNode legs = root.path("routes").get(0).path("legs");
        JsonNode steps = legs.get(0).path("steps");

        for (JsonNode step : steps) {
            String instruction = step.path("maneuver").path("type").asText("");
            String modifier = step.path("maneuver").path("modifier").asText("");
            String streetName = step.path("name").asText("");
            double distance = step.path("distance").asDouble();
            double duration = step.path("duration").asDouble();

            instruction = StringUtils.capitalize(switch (instruction) {
                case "new name" -> "continue";
                case "fork" -> "go";
                case "end of road" -> "road ends";
                case "notification" -> "abrupt change";
                default -> instruction;
            });

            if (!modifier.isEmpty()) instruction += " " + modifier;
            if (!streetName.isEmpty()) instruction += " onto '" + streetName + "'";

            JsonNode coordinates = step.path("geometry").path("coordinates");
            if (!coordinates.isEmpty()) {
                JsonNode coordinate = coordinates.get(0);
                double lon = coordinate.get(0).asDouble();
                double lat = coordinate.get(1).asDouble();
                points.add(new Point(lat, lon, instruction, duration, distance));
            }
        }
        return points;
    }

    private double parseDouble(String json, String name) throws JsonProcessingException {
        JsonNode root = new ObjectMapper().readTree(json);
        return root.path("routes").get(0).path(name).asDouble();
    }

    private Point movePoint(Point start, double dist, double degree) {
        double lat1 = Math.toRadians(start.getLatitude());
        double lon1 = Math.toRadians(start.getLongitude());

        double lat2 = Math.asin(Math.sin(lat1) * Math.cos(dist / R) + Math.cos(lat1) * Math.sin(dist / R) * Math.cos(degree));
        double lon2 = lon1 + Math.atan2(Math.sin(degree) * Math.sin(dist / R) * Math.cos(lat1), Math.cos(dist / R) - Math.sin(lat1) * Math.sin(lat2));

        return new Point(Math.toDegrees(lat2), Math.toDegrees(lon2));
    }

    private GeneratedRoute generateRoute(Point start, Point finish) {
        try {
            GeneratedRoute route = new GeneratedRoute();
            String firstHalf = fetchRoute(start, finish);
            String secondHalf = fetchRoute(finish, start);
            route.setFirstHalf(parseRoute(firstHalf));
            route.setSecondHalf(parseRoute(secondHalf));
            route.setDistance(parseDouble(firstHalf, "distance") + parseDouble(secondHalf, "distance"));
            route.setDuration(parseDouble(firstHalf, "duration") + parseDouble(secondHalf, "duration"));
            return route;
        } catch (JsonProcessingException e) {
            log.error("JSON Processing Exception - OSRM response incomprehensible");
            return null;
        }
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude) {
        Point start = new Point(startLatitude, startLongitude);
        Point finish = new Point(finishLatitude, finishLongitude);
        return generateRoute(start, finish);
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude, int targetDistance) {
        Point start = new Point(startLatitude, startLongitude);
        GeneratedRoute route, bestRoute = null;

        int tolerance = (int) Math.min(MIN_DIST_ERR, targetDistance * MIN_DIST_PCT);
        double lowestDifference = Double.MAX_VALUE;
        double currentDistance = targetDistance / 2.0;

        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            Point finish = movePoint(start, currentDistance, Math.random() * 2 * Math.PI);
            route = generateRoute(start, finish);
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

    @Override
    public void saveRoute(Route route) {
        routeRepository.save(route);
    }

}