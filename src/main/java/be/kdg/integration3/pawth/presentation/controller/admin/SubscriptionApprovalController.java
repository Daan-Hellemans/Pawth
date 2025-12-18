package be.kdg.integration3.pawth.presentation.controller.admin;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.service.SubscriptionService;
import org.springframework.security.access.prepost.PreAuthorize;
import lombok.extern.slf4j.Slf4j;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.user.UserType;
import be.kdg.integration3.pawth.service.subscriptions.SubscriptionService;
import be.kdg.integration3.pawth.service.users.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import java.util.List;

@Slf4j
@Controller
@RequestMapping("/admin")
@PreAuthorize("hasRole('ADMIN')")
public class SubscriptionApprovalController {

    private final SubscriptionService subscriptionService;

    public SubscriptionApprovalController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    @GetMapping("/subscription")
    public String listPending(Model model){
        log.info("Pending subscriptions is being fetched by admin");
        List<Subscription> pending = subscriptionService.findIsPaidFalse();
        model.addAttribute("subscriptions", pending);
        return "admin/subscription";
    }

    @PostMapping("/subscription/{id}/confirm")
    public String confirm(@PathVariable("id") Long id){
        Subscription subscription = subscriptionService.findById(id);
        subscription.setPaid(true);
        subscriptionService.modifyStatus(subscription);
        log.info("Subscription #{} confirmed", id);
        return "redirect:/admin/subscription";
    }
}
