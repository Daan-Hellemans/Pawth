package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.GeneratedRoute;
import be.kdg.integration3.pawth.domain.database.Route;

public interface RouteService {
    GeneratedRoute generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude);
    GeneratedRoute generateRoute(double startLatitude, double startLongitude, int distance);
    void saveRoute(Route route);
}