package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.GeneratedRoute;
import be.kdg.integration3.pawth.service.RouteServiceImpl;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

@Slf4j
@Controller()
@RequestMapping("/generate-route")
public class RouteController {

    private final RouteServiceImpl routeService;

    public RouteController(RouteServiceImpl routeService) {
        this.routeService = routeService;
    }

    @GetMapping()
    public String promptRouteMetrics() {
        log.info("Route generation form requested.");
        return "generatingRoute";
    }

    @PostMapping()
    public String generateRoute(Model model,
                                @RequestParam(name = "start-latitude") double startLatitude,
                                @RequestParam(name = "start-longitude") double startLongitude,
                                @RequestParam(name = "finish-latitude", required = false) Double finishLatitude,
                                @RequestParam(name = "finish-longitude", required = false) Double finishLongitude,
                                @RequestParam(name = "dist-amount", required = false) Double distanceAmount,
                                @RequestParam(name = "dist-unit", required = false) String distanceUnit) {
        if (finishLatitude == null && finishLongitude == null && distanceAmount != null && distanceUnit != null) {
            log.info("Route generation requested with distance.");
            int multiplier = distanceUnit.equals("km") ? 1000 : 1;
            int distance = (int) (distanceAmount * multiplier);
            GeneratedRoute route = routeService.generateRoute(startLatitude, startLongitude, distance);
            model.addAttribute("route", route);
        } else if (finishLatitude != null && finishLongitude != null) {
            log.info("Route generation requested with coordinates only.");
            GeneratedRoute route = routeService.generateRoute(startLatitude, startLongitude, finishLatitude, finishLongitude);
            model.addAttribute("route", route);
        } else {
            log.info("Incomplete route generation requested.");
        }
        return "generatingRoute";
    }

}