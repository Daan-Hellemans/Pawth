package be.kdg.integration3.pawth.service.route.decorator;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.service.route.RouteGenerator;
import be.kdg.integration3.pawth.util.InstructionClassifier;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

public class DogDecorator extends RouteGeneratorDecorator {
    private static final int CANDIDATE_COUNT = 6;
    private final DogPreferences dogPreferences;

    public DogDecorator(RouteGenerator delegate, DogPreferences dogPreferences) {
        super(delegate);
        this.dogPreferences = dogPreferences;
    }

    @Override
    public GeneratedRoute generate(Point start, int targetDistance, RouteGenerationService generator) {
        // Apply max distance constraint
        int adjustedDistance = targetDistance;
        if (dogPreferences != null && dogPreferences.getMaxDistance() != null) {
            adjustedDistance = Math.min(adjustedDistance, dogPreferences.getMaxDistance());
        }

        boolean hasRouteStylePreference = dogPreferences != null && dogPreferences.getRouteStyle() != null;

        if (!hasRouteStylePreference) {
            return delegate.generate(start, adjustedDistance, generator);
        }

        // Determine preference from route style
        boolean preferPark = false;
        boolean preferRoad = false;
        StepType style = dogPreferences.getRouteStyle();
        if (style.equals(StepType.PARK)) {
            preferPark = true;
        } else if (style.equals(StepType.ROAD)) {
            preferRoad = true;
        }

        // weather adjustment is recalculated for each candidate (redundant but maintains decorator pattern)
        // each call independently goes through weather -> base, all candidates receive same weather-adjusted length
        List<GeneratedRoute> candidates = new ArrayList<>();

        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            // WeatherDecorator -> BaseRouteGenerator
            GeneratedRoute route = delegate.generate(start, adjustedDistance, generator);
            if (route == null) continue;
            if (!respectsMaxDuration(route)) continue;

            candidates.add(route);
        }

        if (candidates.isEmpty()) {
            // Fallback: delegate with adjusted distance
            return delegate.generate(start, adjustedDistance, generator);
        }

        GeneratedRoute best = pickBestByPreferredSurface(candidates, preferPark, preferRoad);
        return best != null ? best : delegate.generate(start, adjustedDistance, generator);
    }

    private boolean respectsMaxDuration(GeneratedRoute route) {
        if (dogPreferences == null || dogPreferences.getMaxDuration() == null) return true;

        Duration max = dogPreferences.getMaxDuration();
        long maxSeconds = max.getSeconds();
        double routeSeconds = route.getDuration();

        return routeSeconds <= maxSeconds;
    }

    private GeneratedRoute pickBestByPreferredSurface(List<GeneratedRoute> candidates,
                                                      boolean preferPark,
                                                      boolean preferRoad) {
        if (!preferPark && !preferRoad) {
            return candidates.get(0);
        }

        GeneratedRoute bestRoute = null;
        int bestScore = -1;

        for (GeneratedRoute candidate : candidates) {
            int score = countPreferredSteps(candidate, preferPark, preferRoad);
            if (score > bestScore) {
                bestScore = score;
                bestRoute = candidate;
            }
        }

        return bestRoute;
    }

    private int countPreferredSteps(GeneratedRoute route, boolean preferPark, boolean preferRoad) {
        int count = 0;

        if (route.getFirstHalf() != null) {
            for (Point p : route.getFirstHalf()) {
                String instr = p.getInstruction();
                if (preferPark && InstructionClassifier.isParkInstruction(instr)) count++;
                if (preferRoad && InstructionClassifier.isRoadInstruction(instr)) count++;
            }
        }

        if (route.getSecondHalf() != null) {
            for (Point p : route.getSecondHalf()) {
                String instr = p.getInstruction();
                if (preferPark && InstructionClassifier.isParkInstruction(instr)) count++;
                if (preferRoad && InstructionClassifier.isRoadInstruction(instr)) count++;
            }
        }

        return count;
    }
}
