package be.kdg.integration3.pawth.presentation.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/stats")
public class StatsPageController {

    @GetMapping()
    public String showHeatmapPage() {
        return "distance-heatmap";
    }
}

