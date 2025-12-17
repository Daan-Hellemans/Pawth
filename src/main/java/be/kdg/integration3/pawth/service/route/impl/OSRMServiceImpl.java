package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.exceptions.RouteGenerationException;
import be.kdg.integration3.pawth.service.route.OSRMService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.thymeleaf.util.StringUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

@Slf4j
@Service
public class OSRMServiceImpl implements OSRMService {

    @Value("${osrm.url}")
    private String osrmUrl;

    private final RestTemplate restTemplate;

    public OSRMServiceImpl(RestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Override
    public String fetchRoute(Point start, Point finish) {
        try {
            String url = String.format(Locale.US,
                    "%s/route/v1/foot/%f,%f;%f,%f?%s",
                    osrmUrl,
                    start.getLongitude(),
                    start.getLatitude(),
                    finish.getLongitude(),
                    finish.getLatitude(),
                    "steps=true&overview=full&geometries=geojson"
            );
            log.debug("Fetching route from OSRM: {}", url);
            return restTemplate.getForObject(url, String.class);
        } catch (RestClientException e) {
            log.error("Failed to fetch route from OSRM", e);
            throw new RouteGenerationException("Unable to connect to routing service. Please try again later.");
        }
    }

    @Override
    public List<Point> parseRoute(String json) throws JsonProcessingException {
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

    @Override
    public double parseDouble(String json, String name) throws JsonProcessingException {
        JsonNode root = new ObjectMapper().readTree(json);
        return root.path("routes").get(0).path(name).asDouble();
    }

}