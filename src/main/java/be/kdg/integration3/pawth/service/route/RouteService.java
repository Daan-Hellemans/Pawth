package be.kdg.integration3.pawth.service.route;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;


public interface RouteService {
    int MIN_DISTANCE = DogPreferences.DEFAULT_GOAL / 140;

    GeneratedRoute generateRoute(double startLatitude, double startLongitude, double finishLatitude, double finishLongitude);
    GeneratedRoute generateRoute(double startLatitude, double startLongitude, int distance);
    WalkedRoute saveRoute(WalkedRoute route, Long dogId);
    GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude, int targetDistance);
    GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude);
    WalkedRoute findById(Long id);

    void updateFeedback(Long id, Boolean isSatisfied, String conditions, String note);
}