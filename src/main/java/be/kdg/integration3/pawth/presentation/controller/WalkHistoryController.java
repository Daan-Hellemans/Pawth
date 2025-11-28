package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.WalkHistoryService;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;

import java.util.List;

@Controller
public class WalkHistoryController {

    private final WalkHistoryService service;
    private final UserService userService;

    public WalkHistoryController(WalkHistoryService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    @GetMapping("/history")
    public String history(Model model) {
        User user = userService.getCurrentUser();
        List<WalkedRoute> walks = service.getWalkHistory(user.getId().intValue());

        model.addAttribute("walks", walks);
        return "history";
    }
    @GetMapping("/history/{id}")
    public String walkDetails(@PathVariable("id") int id, Model model) {

        WalkedRoute walk = service.getWalkById(id);
        model.addAttribute("walk", walk);

        return "walk-details";
    }
}
