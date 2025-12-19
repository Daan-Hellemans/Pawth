package be.kdg.integration3.pawth.presentation.controller.startwalk;

import be.kdg.integration3.pawth.config.component.tier.PawthLimitedFeature;
import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.route.completed.*;
import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.presentation.viewmodel.route.WalkedRouteViewModel;
import be.kdg.integration3.pawth.presentation.viewmodel.route.DistanceRouteForm;
import be.kdg.integration3.pawth.presentation.viewmodel.route.FinishRouteForm;
import be.kdg.integration3.pawth.presentation.viewmodel.route.RouteForm;
import be.kdg.integration3.pawth.service.users.UserService;
import be.kdg.integration3.pawth.service.achievements.AchievementsMonthlyService;
import be.kdg.integration3.pawth.service.achievements.AchievementsWalksService;
import be.kdg.integration3.pawth.service.dog.DogService;
import be.kdg.integration3.pawth.service.route.RouteService;
import be.kdg.integration3.pawth.service.weather.RainPredictionService;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Controller()
@RequestMapping("/route")
@PawthTiersApplied
public class RouteController {

    private final RouteService routeService;
    private final UserService userService;
    private final AchievementsMonthlyService achievementsMonthlyService;
    private final AchievementsWalksService achievementsWalksService;
    private final DogService dogService;
    private final RainPredictionService rainPredictionService;

    public RouteController(RouteService routeService,
                           UserService userService,
                           AchievementsMonthlyService achievementsMonthlyService,
                           AchievementsWalksService achievementsWalksService,
                           DogService dogService,
                           RainPredictionService rainPredictionService) {
        this.routeService = routeService;
        this.userService = userService;
        this.achievementsMonthlyService = achievementsMonthlyService;
        this.achievementsWalksService = achievementsWalksService;
        this.dogService = dogService;
        this.rainPredictionService = rainPredictionService;
    }

    @GetMapping("/generate")
    public String promptRouteMetrics(Model model) {
        log.info("Route generation form requested.");
        model.addAttribute("form", new DistanceRouteForm(200, "m"));

        List<Dog> dogs = dogService.getCurrentUsersDogs();
        model.addAttribute("dogs", dogs);

        return "route/route-distance-form";
    }

    /** @deprecated */
    @Deprecated(since = "0.1", forRemoval = false)
    @PostMapping(value = "/generate", params = {"finishLatitude", "finishLongitude"})
    @PawthLimitedFeature(value = "maxRoutes", cacheName = "dailyRouteGenerations")
    public String generateRoute(Model model, @ModelAttribute FinishRouteForm form) {
        log.info("Route generation requested with coordinates only.");

        GeneratedRoute route = routeService.generateRoute(
                form.getStartLatitude(),
                form.getStartLongitude(),
                form.getFinishLatitude(),
                form.getFinishLongitude()
        );

        model.addAttribute("form", form);
        model.addAttribute("route", route);
        return "route/generating-route";
    }

    /** @deprecated */
    @Deprecated(since = "3.0", forRemoval = true)
    @PostMapping(value = "/generate", params = {"distanceAmount", "distanceUnit"})
    @PawthLimitedFeature(value = "maxRoutes", cacheName = "dailyRouteGenerations")
    public String generateRoute(Model model, @ModelAttribute DistanceRouteForm form, @RequestParam(name = "dogId") Long dogId, HttpSession session) {
        log.info("Route generation requested with distance.");

        int multiplier = form.getDistanceUnit().equals("km") ? 1000 : 1;
        int distance = (int) (form.getDistanceAmount() * multiplier);

        GeneratedRoute route = routeService.generateRoute(
                dogId,
                form.getStartLatitude(),
                form.getStartLongitude(),
                distance
        );

        session.setAttribute("CURRENT_ROUTE", route);
        session.setAttribute("CURRENT_DOG_ID", dogId);

        model.addAttribute("form", form);
        model.addAttribute("route", route);
        model.addAttribute("dogId", dogId);
        return "route/generating-route";
    }

    @PawthLimitedFeature(value = "maxRoutes", cacheName = "dailyRouteGenerations")
    @PostMapping(value = "/generate", params = {"startLatitude", "startLongitude", "dogId"})
    public String generateRoute(Model model, @ModelAttribute RouteForm form, @RequestParam(name = "dogId") Long dogId, HttpSession session) {
        log.info("Route generation requested (default)");

        GeneratedRoute route = routeService.generateRoute(
                dogId,
                form.getStartLatitude(),
                form.getStartLongitude()
        );

        session.setAttribute("CURRENT_ROUTE", route);
        session.setAttribute("CURRENT_DOG_ID", dogId);

        model.addAttribute("form", form);
        model.addAttribute("route", route);
        model.addAttribute("dogId", dogId);
        return "route/generating-route";
    }

    @PawthLimitedFeature(value = "maxWalks", cacheName = "dailyWalkGenerations")
    @PostMapping("/save")
    public ResponseEntity<?> save(@RequestBody WalkedRouteViewModel routeViewModel, HttpSession session) {
        WalkedRoute walkedRoute = new WalkedRoute();


        walkedRoute.setUser(userService.getCurrentUser());
        walkedRoute.setStartedAt(OffsetDateTime.parse(routeViewModel.getStartedAt()).toLocalDateTime());
        walkedRoute.setDuration(Duration.ofSeconds(routeViewModel.getDurationSeconds()));
        walkedRoute.setNote(routeViewModel.getNote());
        walkedRoute.setIsSatisfied(routeViewModel.getIsSatisfied());
        if (routeViewModel.getConditions() == null || routeViewModel.getConditions().isEmpty()) {
            walkedRoute.setConditions(null);
        } else {
            try {
                walkedRoute.setConditions(RouteConditions.valueOf(routeViewModel.getConditions()));
            } catch (IllegalArgumentException e) {
                log.warn("Invalid route condition '{}', setting to null", routeViewModel.getConditions());
                walkedRoute.setConditions(null);
            }
        }
        if(routeViewModel.getLatitude() != null || routeViewModel.getLongitude() != null) {
            walkedRoute.setLatitude(routeViewModel.getLatitude());
            walkedRoute.setLongitude(routeViewModel.getLongitude());
        } else {
            walkedRoute.setLatitude(51.1993385);
            walkedRoute.setLongitude(4.3801327);
        }


        if (routeViewModel.getLegs() != null) {
            List<Leg> legs = routeViewModel.getLegs().stream().map(legVM -> {
                Leg leg = new Leg();
                leg.setRoute(walkedRoute);

                if (legVM.getSteps() != null) {
                    List<Step> steps = legVM.getSteps().stream().map(stepVM -> {
                        Step step = new Step();
                        step.setLeg(leg);
                        step.setDistance(stepVM.getDistance());

                        // Safely parse StepType with fallback to ROAD
                        StepType stepType;
                        try {
                            stepType = StepType.valueOf(stepVM.getType().toUpperCase());
                        } catch (IllegalArgumentException | NullPointerException e) {
                            log.warn("Invalid step type '{}', defaulting to ROAD", stepVM.getType());
                            stepType = StepType.ROAD;
                        }
                        step.setType(stepType);

                        step.setIsLit(stepVM.getIsLit());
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

        Long dogId = (Long) session.getAttribute("CURRENT_DOG_ID");
        WalkedRoute saved = routeService.saveRoute(walkedRoute, dogId);

        achievementsMonthlyService.unlockMonthlyWalkAchievements(saved.getUser());
        achievementsWalksService.unlockWalkAchievements(saved.getUser());

        log.info("Route saved and performed.");

        return ResponseEntity.ok(Map.of(
                "message", "Saved",
                "walkId", saved.getId()
        ));
    }

    @GetMapping("/track")
    public String startTracking(HttpSession session, Model model) {
        GeneratedRoute route = (GeneratedRoute) session.getAttribute("CURRENT_ROUTE");
        if (route == null)
            return "redirect:/route/generate";
        model.addAttribute("route", route);
        return "route/track-walk";
    }

    @GetMapping("/walk/{id}")
    public String showWalkFeedback(@PathVariable("id") Long id, Model model) {
        model.addAttribute("walkId", id);
        return "route/walk-feedback";
    }

    @PostMapping("/walk/{id}/feedback")
    public String updateFeedback(@PathVariable("id") Long id,
                                 @RequestParam(required = false, name = "isSatisfied") Boolean isSatisfied,
                                 @RequestParam("conditions") String conditions,
                                 @RequestParam(required = false, name = "notes") String notes) {
        routeService.updateFeedback(id, isSatisfied, conditions, notes);
        return "redirect:/walks/" + id + "/summary";
    }
}
