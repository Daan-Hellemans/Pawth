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
    private final RouteRepository routeRepository;
    private final PreferencesService preferencesService;
    private final RouteGenerationStrategy basicStrategy;
    private final RouteGenerationStrategy preferentialStrategy;
    private final RouteGenerationStrategy weatherStrategy;

    public RouteServiceImpl(RouteGenerationService generator,
                            PreferencesService preferencesService,
                            @Qualifier("basicRouteStrategy") RouteGenerationStrategy basicStrategy,
                            @Qualifier("preferentialRouteStrategy") RouteGenerationStrategy preferentialStrategy,
                            @Qualifier("weatherRouteStrategy" ) RouteGenerationStrategy weatherStrategy,
                            RouteRepository routeRepository) {
        this.generator = generator;
        this.routeRepository = routeRepository;
        this.preferencesService = preferencesService;
        this.basicStrategy = basicStrategy;
        this.preferentialStrategy = preferentialStrategy;
        this.weatherStrategy = weatherStrategy;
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
        return weatherStrategy.generate(start, targetDistance, generator, null, null);
    }

    @Override
    public GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude, int targetDistance) {
        Point start = new Point(startLatitude, startLongitude);

        UserPreferences userPrefs = preferencesService.getUserPreferences();
        DogPreferences dogPrefs = preferencesService.getDogPreferences(dogId);

        boolean usePreferences = shouldUsePreferences(userPrefs, dogPrefs);

        RouteGenerationStrategy strategy = usePreferences ? preferentialStrategy : weatherStrategy;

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