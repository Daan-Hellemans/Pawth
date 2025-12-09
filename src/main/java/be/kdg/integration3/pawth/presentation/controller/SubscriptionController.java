package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import be.kdg.integration3.pawth.service.SubscriptionService;
import be.kdg.integration3.pawth.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

@Controller
@RequestMapping("/subscription")
@PawthTiersApplied
public class SubscriptionController {

    private SubscriptionService subscriptionService;
    private UserService userService;

    public SubscriptionController(SubscriptionService subscriptionService, UserService userService) {
        this.subscriptionService = subscriptionService;
        this.userService = userService;
    }

    @GetMapping()
    public String showSubscription(Model model) {
        List<Tier> tiers = subscriptionService.findAll();
        Long userId = userService.getCurrentUser().getId();
        tiers.sort(Comparator.comparingLong(Tier::getId));
        model.addAttribute("tiers", tiers);
        model.addAttribute("stationPrice", WeatherStation.PRICE);
        model.addAttribute("currentSubscription", subscriptionService.getCurrentSubscription(userId));
        return "subscription";
    }

    @PostMapping("/request/{tierId}")
    public String requestSubscription(@PathVariable("tierId") Long tierId) {
        Long userId = userService.getCurrentUser().getId();
        subscriptionService.requestSubscription(userId, tierId);
        return "redirect:/subscription/pending";
    }

    @GetMapping("/pending")
    public String pendingPage() {
        return "subscriptionPending";
    }

    @GetMapping("/cancel")
    public String cancelSubscriptionPage(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("currentSubscription", subscriptionService.getCurrentSubscription(userId));
        return "subscriptionCancel";
    }

    @PostMapping("/cancel")
    public String cancelSubscription() {
        Long userId = userService.getCurrentUser().getId();
        subscriptionService.cancelSubscription(userId);
        return "redirect:/subscription";
    }
}

