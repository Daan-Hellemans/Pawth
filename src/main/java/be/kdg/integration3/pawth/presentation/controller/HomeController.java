package be.kdg.integration3.pawth.presentation.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class HomeController {

    @GetMapping("/")
    public String home() {
        // resolves to src/main/resources/templates/index.html
        log.info("Forwarded to home/index page");
        return "index";
    }
}
