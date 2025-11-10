package be.kdg.integration3.pawth.presentation;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller()
@RequestMapping("/route")
public class RouteController {

    @GetMapping("/form")
    public String generateRoute() {
        return "generate-route";
    }

}