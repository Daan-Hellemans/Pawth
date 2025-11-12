package be.kdg.integration3.pawth.presentation;

import be.kdg.integration3.pawth.service.RouteService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller()
@RequestMapping("/route")
public class RouteController {

    private final RouteService routeService;

    public RouteController(RouteService routeService) {
        this.routeService = routeService;
    }

    @GetMapping("/form")
    public String promptRouteMetrics() {
        return "generate-route";
    }

    @PostMapping("/generate")
    public String generateRoute(Model model, double startLatitude, double startLongitude, Double finishLatitude, Double finishLongitude, Double distanceAmount, String distanceUnit) {
        // TODO: Save the generated route to the model
        if (finishLatitude == null && finishLongitude == null && distanceAmount != null && distanceUnit != null) {
            int multiplier = distanceUnit.equals("km") ? 1000 : 1;
            routeService.generateRoute(startLatitude, startLongitude, (int) (distanceAmount * multiplier));
        } else if (finishLatitude != null && finishLongitude != null) {
            routeService.generateRoute(startLatitude, startLongitude, finishLatitude, finishLongitude);
        }
        return "generate-route";
    }

}