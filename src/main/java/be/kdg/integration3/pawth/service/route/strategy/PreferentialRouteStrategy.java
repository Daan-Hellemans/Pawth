package be.kdg.integration3.pawth.service.route.strategy;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

@Component("preferentialRouteStrategy")
public class PreferentialRouteStrategy extends BasicRouteGenerationStrategy implements RouteGenerationStrategy {

    private static final int CANDIDATE_COUNT = 6;

    public PreferentialRouteStrategy() {
        // No dependencies needed
    }

    @Override
    public GeneratedRoute generate(Point start,
                                   int targetDistance,
                                   RouteGenerationService generator,
                                   UserPreferences userPrefs,
                                   DogPreferences dogPrefs) {

        // 1. Apply dog maxDistance
        int adjustedDistance = targetDistance;
        if (dogPrefs != null && dogPrefs.getMaxDistance() != null) {
            adjustedDistance = Math.min(adjustedDistance, dogPrefs.getMaxDistance());
        }

        // 2. Derive preference from DogPreferences.routeStyle (StepType)
        boolean preferPark = false;
        boolean preferRoad = false;
        if (dogPrefs != null && dogPrefs.getRouteStyle() != null) {
            String style = dogPrefs.getRouteStyle().name().toLowerCase();
            if (style.contains("park") || style.contains("path") || style.contains("trail")) {
                preferPark = true;
            } else if (style.contains("road") || style.contains("street")) {
                preferRoad = true;
            }
        }

        // 3. Generate up to 6 candidate routes
        List<GeneratedRoute> candidates = new ArrayList<>();
        double baseDistance = adjustedDistance / 2.0;

        for (int i = 0; i < CANDIDATE_COUNT; i++) {
            double bearing = Math.random() * 2 * Math.PI;
            Point finish = movePoint(start, baseDistance, bearing);

            GeneratedRoute route = generator.generateRoute(start, finish);
            if (route == null) continue;
            if (!respectsMaxDuration(route, dogPrefs)) continue;

            // For debugging: log instructions of first candidate once
            if (candidates.isEmpty()) {
                debugInstructions(route);
            }

            candidates.add(route);
        }

        if (candidates.isEmpty()) {
            // Fallback to basic behaviour if nothing satisfies constraints
            return super.generate(start, adjustedDistance, generator, userPrefs, dogPrefs);
        }

        // 4. Pick the candidate with the most steps of the preferred style (park vs road)
        GeneratedRoute best = pickBestByPreferredSurface(candidates, preferPark, preferRoad);

        return best != null
                ? best
                : super.generate(start, adjustedDistance, generator, userPrefs, dogPrefs);
    }

    private boolean respectsMaxDuration(GeneratedRoute route, DogPreferences dogPrefs) {
        if (dogPrefs == null || dogPrefs.getMaxDuration() == null) return true;

        Duration max = dogPrefs.getMaxDuration();
        long maxSeconds = max.getSeconds();
        double routeSeconds = route.getDuration(); // seconds from OSRM

        return routeSeconds <= maxSeconds;
    }

    private GeneratedRoute pickBestByPreferredSurface(List<GeneratedRoute> candidates,
                                                      boolean preferPark,
                                                      boolean preferRoad) {
        if (!preferPark && !preferRoad) {
            // No explicit style preference: just return first candidate
            return candidates.get(0);
        }


        int index = 0;
        for (GeneratedRoute candidate : candidates) {
            int score = countPreferredSteps(candidate, preferPark, preferRoad);
            index++;
        }

        GeneratedRoute bestRoute = null;
        int bestScore = -1;
        int bestIndex = -1;

        index = 0;
        for (GeneratedRoute candidate : candidates) {
            int score = countPreferredSteps(candidate, preferPark, preferRoad);
            if (score > bestScore) {
                bestScore = score;
                bestRoute = candidate;
                bestIndex = index;
            }
            index++;
        }

        return bestRoute;
    }

    private int countPreferredSteps(GeneratedRoute route, boolean preferPark, boolean preferRoad) {
        int count = 0;

        if (route.getFirstHalf() != null) {
            for (Point p : route.getFirstHalf()) {
                String instr = p.getInstruction();
                if (preferPark && isParkInstruction(instr)) count++;
                if (preferRoad && isRoadInstruction(instr)) count++;
            }
        }

        if (route.getSecondHalf() != null) {
            for (Point p : route.getSecondHalf()) {
                String instr = p.getInstruction();
                if (preferPark && isParkInstruction(instr)) count++;
                if (preferRoad && isRoadInstruction(instr)) count++;
            }
        }

        return count;
    }

    private void debugInstructions(GeneratedRoute route) {
        if (route.getFirstHalf() != null) {
            for (Point p : route.getFirstHalf()) {
            }
        }
        if (route.getSecondHalf() != null) {
            for (Point p : route.getSecondHalf()) {
            }
        }
    }

    private boolean isParkInstruction(String instruction) {
        if (instruction == null) return false;
        // TEMP: anything that is not clearly classified as road
        // is treated as "park-like" so you can see different scores.
        return !isRoadInstruction(instruction);
    }

    private boolean isRoadInstruction(String instruction) {
        if (instruction == null) return false;
        String lower = instruction.toLowerCase();
        // Matches your sample: "Depart left onto 'Kipdorpvest'", etc.
        return lower.contains("depart")
                || lower.contains("arrive")
                || lower.contains("straat")
                || lower.contains("vest")
                || lower.contains("weg")
                || lower.contains("laan")
                || lower.contains("road")
                || lower.contains("street")
                || lower.contains("avenue")
                || lower.contains("residential");
    }
}
