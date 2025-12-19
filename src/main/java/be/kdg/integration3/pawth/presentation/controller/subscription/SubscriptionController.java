package be.kdg.integration3.pawth.presentation.controller.subscription;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.subscription.Tier;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import lombok.extern.slf4j.Slf4j;
import be.kdg.integration3.pawth.service.subscriptions.SubscriptionService;
import be.kdg.integration3.pawth.service.users.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.Comparator;
import java.util.List;

@Slf4j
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
        log.info("Showing all tiers to user");
        List<Tier> tiers = subscriptionService.findAll();
        Long userId = userService.getCurrentUser().getId();
        tiers.sort(Comparator.comparingLong(Tier::getId));
        model.addAttribute("tiers", tiers);
        model.addAttribute("stationPrice", WeatherStation.PRICE);
        model.addAttribute("currentSubscription", subscriptionService.getCurrentSubscription(userId));
        return "subscriptions/subscription";
    }

    @PostMapping("/request/{tierId}")
    public String requestSubscription(@PathVariable("tierId") Long tierId) {
        Long userId = userService.getCurrentUser().getId();
        subscriptionService.requestSubscription(userId, tierId);
        log.info("User asked for a subscription");
        return "redirect:/subscription/pending";
    }

    @GetMapping("/pending")
    public String pendingPage() {
        return "subscriptions/subscription-pending";
    }

    @GetMapping("/cancel")
    public String cancelSubscriptionPage(Model model) {
        Long userId = userService.getCurrentUser().getId();
        model.addAttribute("currentSubscription", subscriptionService.getCurrentSubscription(userId));
        return "subscriptions/subscription-cancel";
    }

    @PostMapping("/cancel")
    public String cancelSubscription() {
        Long userId = userService.getCurrentUser().getId();
        subscriptionService.cancelSubscription(userId);
        log.info("User cancelled their subscription");
        return "redirect:/subscription";
    }
}

