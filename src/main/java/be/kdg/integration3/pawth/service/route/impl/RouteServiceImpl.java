package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.completed.RouteConditions;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.repository.RouteRepository;
import be.kdg.integration3.pawth.service.PreferencesService;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.dog.DogService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteService;
import be.kdg.integration3.pawth.service.route.decorator.RouteGenerator;
import be.kdg.integration3.pawth.service.route.decorator.RouteGeneratorFactory;
import jakarta.transaction.Transactional;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.ArrayList;

@Slf4j
@Service
public class RouteServiceImpl implements RouteService {

    private final RouteGenerationService generator;
    private final RouteRepository routeRepository;
    private final PreferencesService preferencesService;
    private final UserService userService;
    private final DogService dogService;
    private final RouteGeneratorFactory generatorFactory;

    public RouteServiceImpl(RouteGenerationService generator,
                            PreferencesService preferencesService,
                            RouteRepository routeRepository,
                            UserService userService,
                            DogService dogService,
                            RouteGeneratorFactory generatorFactory) {
        this.generator = generator;
        this.routeRepository = routeRepository;
        this.preferencesService = preferencesService;
        this.userService = userService;
        this.dogService = dogService;
        this.generatorFactory = generatorFactory;
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude,
                                        double finishLatitude, double finishLongitude) {
        Point start = new Point(startLatitude, startLongitude);
        Point finish = new Point(finishLatitude, finishLongitude);
        return generator.generateRoute(start, finish);
    }

    @Override
    public GeneratedRoute generateRoute(double startLatitude, double startLongitude, int targetDistance) {
        Point start = new Point(startLatitude, startLongitude);
        RouteGenerator routeGenerator = generatorFactory.createWeatherOnlyGenerator();
        return routeGenerator.generate(start, targetDistance, generator);
    }

    @Override
    public GeneratedRoute generateRoute(Long dogId,
                                        double startLatitude,
                                        double startLongitude,
                                        int targetDistance) {

        Point start = new Point(startLatitude, startLongitude);

        UserPreferences userPrefs = preferencesService.getUserPreferences();
        DogPreferences dogPrefs = preferencesService.getDogPreferences(dogId);

        RouteGenerator routeGenerator = generatorFactory.createGenerator(userPrefs, dogPrefs, true);

        log.info("Using generator {} for dog {} (distance {} m)",
                routeGenerator.getClass().getSimpleName(), dogId, targetDistance);

        return routeGenerator.generate(start, targetDistance, generator);
    }

    @Override
    @Transactional
    public GeneratedRoute generateRoute(Long dogId, double startLatitude, double startLongitude) {
        int distance = 2950;
        DogPreferences dogPreferences = dogService.getDogById(dogId).getPreferences();
        switch (dogPreferences.getGoalType()) {
            case METERS -> distance = dogPreferences.getWeeklyGoal();
        }
        return generateRoute(dogId, startLatitude, startLongitude, distance);
    }

    @Override
    @Transactional
    public WalkedRoute findById(Long id) {
        WalkedRoute wr = routeRepository.findById(id);
        // Initialize legs and steps (lazy collections)
        wr.getLegs().size();
        wr.getLegs().forEach(leg -> leg.getSteps().size());
        return wr;
    }

    @Override
    @Transactional
    public void updateFeedback(Long id, Boolean isSatisfied, String conditions, String note) {
        WalkedRoute route = routeRepository.findById(id);

        if(isSatisfied != null){
            route.setIsSatisfied(isSatisfied);
        } else {
            route.setIsSatisfied(false);
        }
        if (conditions != null) {
            route.setConditions(RouteConditions.valueOf(conditions));
        }
        route.setNote(note);

        routeRepository.save(route);
    }

    private boolean shouldUsePreferences(UserPreferences userPrefs, DogPreferences dogPrefs) {
        return (dogPrefs != null && dogPrefs.isAppliable())
                || (userPrefs != null && userPrefs.isAppliable());
    }

    @Override
    @Transactional
    public WalkedRoute saveRoute(WalkedRoute route) {
        // For now associate all current user's dogs
        route.setDogs(new ArrayList<>(userService.getCurrentUser().getDogs()));
        return routeRepository.save(route);
    }
}
