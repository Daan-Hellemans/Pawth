package be.kdg.integration3.pawth.service.route.impl;

import be.kdg.integration3.pawth.domain.route.completed.StepType;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.domain.route.generated.Point;
import be.kdg.integration3.pawth.exceptions.RouteGenerationException;
import be.kdg.integration3.pawth.service.route.OSRMService;
import be.kdg.integration3.pawth.service.route.RouteGenerationService;
import be.kdg.integration3.pawth.util.InstructionClassifier;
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

            if (firstHalf == null || secondHalf == null) {
                log.error("OSRM service returned null response");
                throw new RouteGenerationException("Failed to fetch route from OSRM service");
            }

            route.setFirstHalf(osrmService.parseRoute(firstHalf));
            route.setSecondHalf(osrmService.parseRoute(secondHalf));

            classifyStepTypes(route);

            route.setDistance(osrmService.parseDouble(firstHalf, "distance")
                    + osrmService.parseDouble(secondHalf, "distance"));
            route.setDuration(osrmService.parseDouble(firstHalf, "duration")
                    + osrmService.parseDouble(secondHalf, "duration"));

            return route;
        } catch (JsonProcessingException e) {
            log.error("JSON Processing Exception - OSRM response incomprehensible", e);
            throw new RouteGenerationException("Failed to parse route from OSRM service");
        } catch (RouteGenerationException e) {
            throw e;
        } catch (Exception e) {
            log.error("Unexpected error generating route", e);
            throw new RouteGenerationException("Failed to generate route");
        }
    }

    private void classifyStepTypes(GeneratedRoute route) {
        if (route.getFirstHalf() != null) {
            for (Point p : route.getFirstHalf()) {
                boolean road = InstructionClassifier.isRoadInstruction(p.getInstruction());
                p.setStepType(road ? StepType.ROAD : StepType.PARK);
            }
        }
        if (route.getSecondHalf() != null) {
            for (Point p : route.getSecondHalf()) {
                boolean road = InstructionClassifier.isRoadInstruction(p.getInstruction());
                p.setStepType(road ? StepType.ROAD : StepType.PARK);
            }
        }
    }


}