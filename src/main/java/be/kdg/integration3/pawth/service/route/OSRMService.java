package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.route.generated.Point;
import com.fasterxml.jackson.core.JsonProcessingException;

import java.util.List;

public interface OSRMService {
    String fetchRoute(Point start, Point finish);
    List<Point> parseRoute(String json) throws JsonProcessingException;
    double parseDouble(String json, String name) throws JsonProcessingException;
}
