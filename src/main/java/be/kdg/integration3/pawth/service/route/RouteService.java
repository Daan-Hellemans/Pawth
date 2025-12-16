package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;


public interface RouteService {
    GeneratedRoute generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude);
    GeneratedRoute generateRoute(double startLatitude, double startLongitude, int distance);
    WalkedRoute saveRoute(WalkedRoute route);
    GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude, int targetDistance);
    GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude);
    WalkedRoute findById(Long id);

    void updateFeedback(Long id, Boolean isSatisfied, String conditions, String note);
}