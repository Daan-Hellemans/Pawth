package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.PawthTiersApplied;
import be.kdg.integration3.pawth.presentation.viewmodel.WalkSummary;
import be.kdg.integration3.pawth.service.route.WalkSummaryService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@PawthTiersApplied
public class WalkSummaryController {

    private final WalkSummaryService walkSummaryService;

    public WalkSummaryController(WalkSummaryService walkSummaryService) {
        this.walkSummaryService = walkSummaryService;
    }

    @GetMapping("/walks/{walkId}/summary")
    public String showSummary(@PathVariable("walkId") Long walkId, Model model) {
        WalkSummary summary = walkSummaryService.getWalkSummary(walkId);
        model.addAttribute("summary", summary);
        return "walk-summary";
    }
}
