package be.kdg.integration3.pawth.presentation.controller.startwalk;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.presentation.viewmodel.route.WalkSummary;
import be.kdg.integration3.pawth.service.route.WalkSummaryService;
import be.kdg.integration3.pawth.service.tier.TierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@Controller
@PawthTiersApplied
public class WalkSummaryController {

    private final WalkSummaryService walkSummaryService;
    private final TierService tierService;

    public WalkSummaryController(WalkSummaryService walkSummaryService, TierService tierService) {
        this.walkSummaryService = walkSummaryService;
        this.tierService = tierService;
    }

    @GetMapping("/walks/{walkId}/summary")
    public String showSummary(@PathVariable("walkId") Long walkId, Model model) {
        if (!tierService.getCurrentTier().isHasDetails())
            return "redirect:/dashboard";
        WalkSummary summary = walkSummaryService.getWalkSummary(walkId);
        model.addAttribute("summary", summary);
        return "walk-summary";
    }
}
