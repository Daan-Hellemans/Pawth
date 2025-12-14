package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.completed.StepType;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.service.route.OSRMService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import com.fasterxml.jackson.core.JsonProcessingException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class RouteGenerationServiceImpl implements RouteGenerationService {

    private final OSRMService osrmService;


    public RouteGenerationServiceImpl(OSRMService osrmService) {
        this.osrmService = osrmService;


    }

    @Override
    public GeneratedRoute generateRoute(Point start, Point finish) {
        try {
            GeneratedRoute route = new GeneratedRoute();
            String firstHalf = osrmService.fetchRoute(start, finish);
            String secondHalf = osrmService.fetchRoute(finish, start);

            route.setFirstHalf(osrmService.parseRoute(firstHalf));
            route.setSecondHalf(osrmService.parseRoute(secondHalf));

            classifyStepTypes(route);

            route.setDistance(osrmService.parseDouble(firstHalf, "distance")
                    + osrmService.parseDouble(secondHalf, "distance"));
            route.setDuration(osrmService.parseDouble(firstHalf, "duration")
                    + osrmService.parseDouble(secondHalf, "duration"));

            return route;
        } catch (JsonProcessingException e) {
            log.error("JSON Processing Exception - OSRM response incomprehensible");
            return null;
        }
    }

    private void classifyStepTypes(GeneratedRoute route) {
        if (route.getFirstHalf() != null) {
            for (Point p : route.getFirstHalf()) {
                String instruction = p.getInstruction();
                if (instruction == null) continue;

                String lower = instruction.toLowerCase();
                boolean road =
                        lower.contains("depart")
                                || lower.contains("arrive")
                                || lower.contains("straat")
                                || lower.contains("vest")
                                || lower.contains("weg")
                                || lower.contains("laan")
                                || lower.contains("road")
                                || lower.contains("street")
                                || lower.contains("avenue")
                                || lower.contains("residential");
                p.setStepType(road ? StepType.ROAD : StepType.PARK);
            }
        }
        if (route.getSecondHalf() != null) {
            for (Point p : route.getSecondHalf()) {
                String instruction = p.getInstruction();
                if (instruction == null) continue;

                String lower = instruction.toLowerCase();
                boolean road =
                        lower.contains("depart")
                                || lower.contains("arrive")
                                || lower.contains("straat")
                                || lower.contains("vest")
                                || lower.contains("weg")
                                || lower.contains("laan")
                                || lower.contains("road")
                                || lower.contains("street")
                                || lower.contains("avenue")
                                || lower.contains("residential");
                p.setStepType(road ? StepType.ROAD : StepType.PARK);
            }
        }
    }


}