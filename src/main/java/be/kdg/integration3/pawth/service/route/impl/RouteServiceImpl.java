package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RouteServiceImpl implements RouteService {

    private final RouteGenerationService generator;

    public RouteServiceImpl(RouteGenerationService generator) {
        this.generator = generator;
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude) {
        Point start = new Point(startLatitude, startLongitude);
        Point finish = new Point(finishLatitude, finishLongitude);
        return generator.generateRoute(start, finish);
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude, int targetDistance) {
        Point start = new Point(startLatitude, startLongitude);
        return generator.generateRoute(start, targetDistance);
    }

}