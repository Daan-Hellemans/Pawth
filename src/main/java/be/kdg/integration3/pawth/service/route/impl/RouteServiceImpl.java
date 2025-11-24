package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.repository.RouteRepository;
import be.kdg.integration3.pawth.service.PreferencesService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteService;
import jakarta.transaction.Transactional;
import be.kdg.integration3.pawth.service.route.strategy.RouteGenerationStrategy;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RouteServiceImpl implements RouteService {

    private final RouteGenerationService generator;
    private RouteRepository routeRepository;
    private final PreferencesService preferencesService;

    public RouteServiceImpl(RouteGenerationService generator, RouteRepository routeRepository) {
    private final RouteGenerationStrategy basicStrategy;
    private final RouteGenerationStrategy preferentialStrategy;

    public RouteServiceImpl(RouteGenerationService generator,
                            PreferencesService preferencesService,
                            @Qualifier("basicRouteStrategy") RouteGenerationStrategy basicStrategy,
                            @Qualifier("preferentialRouteStrategy") RouteGenerationStrategy preferentialStrategy) {
        this.generator = generator;
        this.routeRepository = routeRepository;
        this.preferencesService = preferencesService;
        this.basicStrategy = basicStrategy;
        this.preferentialStrategy = preferentialStrategy;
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
        return basicStrategy.generate(start, targetDistance, generator, null, null);
    }

    @Override
    public GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude, int targetDistance) {
        Point start = new Point(startLatitude, startLongitude);

        UserPreferences userPrefs = preferencesService.getUserPreferences();
        DogPreferences dogPrefs = preferencesService.getDogPreferences(dogId);

        boolean usePreferences = shouldUsePreferences(userPrefs, dogPrefs);

        RouteGenerationStrategy strategy = usePreferences ? preferentialStrategy : basicStrategy;

        log.info("Using strategy: {}", strategy.getClass().getSimpleName());

        return strategy.generate(start, targetDistance, generator, userPrefs, dogPrefs);
    }


    private boolean shouldUsePreferences(UserPreferences userPrefs, DogPreferences dogPrefs) {
        return (dogPrefs != null && dogPrefs.isActive())
                || (userPrefs != null && userPrefs.isActive());
    }


    @Override
    @Transactional
    public WalkedRoute saveRoute(WalkedRoute route) {
        return routeRepository.save(route);
    }

}