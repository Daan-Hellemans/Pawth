package be.kdg.integration3.pawth.service;

import org.springframework.stereotype.Service;

@Service
public class RouteService {

    public void generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude) {
        // TODO: Simplest, just get the route between A and B
    }

    public void generateRoute(double startLatitude, double startLongitude, int distance) {
        // TODO: A bit harder, generate a route by just the distance of it
    }

}