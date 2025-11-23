package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.route.generated.GeneratedRoute;
import be.kdg.integration3.pawth.presentation.viewmodel.route.DistanceRouteForm;
import be.kdg.integration3.pawth.presentation.viewmodel.route.FinishRouteForm;
import be.kdg.integration3.pawth.service.route.impl.RouteServiceImpl;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller()
@RequestMapping("/generate-route")
public class RouteController {

    private final RouteServiceImpl routeService;

    public RouteController(RouteServiceImpl routeService) {
        this.routeService = routeService;
    }

    @GetMapping()
    public String promptRouteMetrics(Model model) {
        log.info("Route generation form requested.");
        model.addAttribute("form", new DistanceRouteForm(2500, "m"));
        return "generatingRoute";
    }

    @PostMapping(params = {"finishLatitude", "finishLongitude"})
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
        return "generatingRoute";
    }

    @PostMapping(params = {"distanceAmount", "distanceUnit"})
    public String generateRoute(Model model, @ModelAttribute DistanceRouteForm form, HttpSession session) {
        log.info("Route generation requested with distance.");

        int multiplier = form.getDistanceUnit().equals("km") ? 1000 : 1;
        int distance = (int) (form.getDistanceAmount() * multiplier);

        GeneratedRoute route = routeService.generateRoute(
                form.getStartLatitude(),
                form.getStartLongitude(),
                distance
        );

        session.setAttribute("CURRENT_ROUTE", route);

        model.addAttribute("form", form);
        model.addAttribute("route", route);
        return "generatingRoute";
    }

    @GetMapping("/track-walk")
    public String startTracking(HttpSession session, Model model) {
        GeneratedRoute route = (GeneratedRoute) session.getAttribute("CURRENT_ROUTE");
        if (route == null)
            return "redirect:/generate-route";
        model.addAttribute("route", route);
        return "track-walk";
    }

}