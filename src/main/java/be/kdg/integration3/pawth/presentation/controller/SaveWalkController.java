package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.route.completed.*;
import be.kdg.integration3.pawth.presentation.viewmodel.WalkedRouteViewModel;
import be.kdg.integration3.pawth.service.achievements.AchievementsMonthlyService;
import be.kdg.integration3.pawth.service.achievements.AchievementsWalksService;
import be.kdg.integration3.pawth.service.route.RouteService;
import be.kdg.integration3.pawth.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/route")
public class SaveWalkController {
    private final RouteService routeService;
    private final UserService userService;
    private final AchievementsMonthlyService achievementsMonthlyService;
    private final AchievementsWalksService achievementsWalksService;


    public SaveWalkController(RouteService routeService, UserService userService, AchievementsMonthlyService achievementsMonthlyService, AchievementsWalksService achievementsWalksService) {
        this.routeService = routeService;
        this.userService = userService;
        this.achievementsMonthlyService = achievementsMonthlyService;
        this.achievementsWalksService = achievementsWalksService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody WalkedRouteViewModel routeViewModel) {
        WalkedRoute walkedRoute = new WalkedRoute();

        walkedRoute.setUser(userService.getCurrentUser());
        walkedRoute.setStartedAt(OffsetDateTime.parse(routeViewModel.getStartedAt()).toLocalDateTime());
        walkedRoute.setDuration(Duration.ofSeconds(routeViewModel.getDurationSeconds()));
        walkedRoute.setNote(routeViewModel.getNote());
        walkedRoute.setIsSatisfied(routeViewModel.getIsSatisfied());
        walkedRoute.setConditions(RouteConditions.valueOf(routeViewModel.getConditions()));
        walkedRoute.setLatitude(routeViewModel.getLatitude());
        walkedRoute.setLongitude(routeViewModel.getLongitude());

        if (routeViewModel.getLegs() != null) {
            List<Leg> legs = routeViewModel.getLegs().stream().map(legVM -> {
                Leg leg = new Leg();
                leg.setRoute(walkedRoute);

                if (legVM.getSteps() != null) {
                    List<Step> steps = legVM.getSteps().stream().map(stepVM -> {
                        Step step = new Step();
                        step.setLeg(leg);
                        step.setDistance(stepVM.getDistance());
                        step.setType(StepType.valueOf(stepVM.getType().toUpperCase()));
                        step.setIsLit(stepVM.getLit());
                        step.setLatitude(stepVM.getLatitude());
                        step.setLongitude(stepVM.getLongitude());
                        return step;
                    }).collect(Collectors.toList());
                    leg.setSteps(steps);
                }
                return leg;
            }).collect(Collectors.toList());

            walkedRoute.setLegs(legs);
        }

        WalkedRoute saved = routeService.saveRoute(walkedRoute);
        achievementsMonthlyService.unlockMonthlyWalkAchievements(saved.getUser());
        achievementsWalksService.unlockWalkAchievements(saved.getUser());


        return ResponseEntity.ok(Map.of(
                "message", "Saved",
                "walkId", saved.getId()
        ));
    }
}
