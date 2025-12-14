package be.kdg.integration3.pawth.presentation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class TeamController {

    @GetMapping("/team")
    public String showTeamPage() {
        return "team";
    }
}
