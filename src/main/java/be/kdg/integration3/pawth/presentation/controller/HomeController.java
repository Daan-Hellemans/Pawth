package be.kdg.integration3.pawth.presentation.controller;

import org.springframework.security.core.Authentication;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Slf4j
@Controller
public class HomeController {

    @GetMapping(value = {"", "/"})
    public String home(Authentication authentication) {
        if (authentication != null && authentication.isAuthenticated()) {
            log.info("User is logged in, forwarding to dashboard");
            return "redirect:/dashboard";
        }
        log.info("User unauthenticated, forwarding to start page");
        return "redirect:/start";
    }

    @GetMapping(value = {"/start", "/home", "/index"})
    public String start() {
        return "index";
    }
}
