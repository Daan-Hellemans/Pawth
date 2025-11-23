package be.kdg.integration3.pawth.presentation.controller;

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

    public WalkHistoryController(WalkHistoryService service) {
        this.service = service;
    }

    @GetMapping("/history")
    public String history(Model model) {
        Integer userId = 1;
        List<WalkedRoute> walks = service.getWalkHistory(userId);

        model.addAttribute("walks", walks);
        return "history";
    }
    @GetMapping("/history/{id}")
    public String walkDetails(@PathVariable int id, Model model) {

        WalkedRoute walk = service.getWalkById(id);
        model.addAttribute("walk", walk);

        return "walk-details";
    }
}
