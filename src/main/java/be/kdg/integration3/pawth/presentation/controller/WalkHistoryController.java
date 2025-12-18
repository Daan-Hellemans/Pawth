package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.UserService;
import be.kdg.integration3.pawth.service.WalkHistoryService;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.stereotype.Controller;

import java.util.List;

@Slf4j
@Controller
@RequestMapping("/history")
@PawthTiersApplied
public class WalkHistoryController {

    private final WalkHistoryService service;
    private final UserService userService;

    public WalkHistoryController(WalkHistoryService service, UserService userService) {
        this.service = service;
        this.userService = userService;
    }

    @GetMapping
    public String history(Model model) {
        User user = userService.getCurrentUser();
        List<WalkedRoute> walks = service.getWalkHistory(user.getId().intValue());

        model.addAttribute("walks", walks);
        log.info("Showing walk history");
        return "history";
    }

    @GetMapping("/{id}")
    public String walkDetails(@PathVariable("id") int id, Model model) {

        WalkedRoute walk = service.getWalkById(id);
        model.addAttribute("walk", walk);

        log.info("Showing walk details from history");
        return "walk-details";
    }

    @PostMapping(value = {"/{id}/edit-note", "/{id}/edit/note"})
    public String editWalkNote(@PathVariable("id") Long id, @RequestParam(name = "note", required = false) String note) {
        service.updateNote(id, note);
        return "redirect:/history/" + id;
    }

}