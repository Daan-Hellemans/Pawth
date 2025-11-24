package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.service.TierService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

@Controller()
@RequestMapping("/subscription")
public class SubscriptionController {
    private TierService tierService;

    public SubscriptionController(TierService tierService) {
        this.tierService = tierService;
    }

    @GetMapping()
    public String showSubscription(Model model) {
        List<Tier> tiers = tierService.findAll();
        model.addAttribute("stationPrice", WeatherStation.PRICE);
        model.addAttribute("tiers", tiers);
        return "subscriptions";
    }
}
