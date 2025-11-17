package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.database.Route;
import be.kdg.integration3.pawth.domain.database.enums.RouteCondition;
import be.kdg.integration3.pawth.presentation.viewmodel.RouteViewModel;
import be.kdg.integration3.pawth.service.RouteService;
import be.kdg.integration3.pawth.service.TestUserServiceImpl;
import be.kdg.integration3.pawth.service.UserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Map;

@RestController
@RequestMapping("/route")
public class SaveWalkController {
    private RouteService routeService;
    private UserService userService;

    public SaveWalkController(RouteService routeService, UserService userService) {
        this.routeService = routeService;
        this.userService = userService;
    }

    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody RouteViewModel routeViewModel) {
        Route route = new Route();
        route.setUser(userService.getCurrentUser());
        String startedAt = routeViewModel.getStartedAt().replace("Z", "");
        route.setStartedAt(LocalDateTime.parse(startedAt));
        route.setDuration(Duration.ofSeconds(routeViewModel.getDurationSeconds()));
        route.setIsSatisfied(routeViewModel.getSatisfied());
        route.setConditions(RouteCondition.valueOf(routeViewModel.getConditions().toUpperCase()));

        routeService.saveRoute(route);

        return ResponseEntity.ok().body(Map.of("message", "Saved"));
    }
}
