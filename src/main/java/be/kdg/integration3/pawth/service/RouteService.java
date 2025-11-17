package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.Route;

public interface RouteService {
    Route generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude);
    Route generateRoute(double startLatitude, double startLongitude, int distance);
}