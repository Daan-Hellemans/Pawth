package be.kdg.integration3.pawth.presentation.controller.admin;

import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.user.UserType;
import be.kdg.integration3.pawth.service.SubscriptionService;
import be.kdg.integration3.pawth.service.UserService;
import lombok.extern.slf4j.Slf4j;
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
public class SubscriptionApprovalController {

    private SubscriptionService subscriptionService;
    private UserService userService;

    public SubscriptionApprovalController(SubscriptionService subscriptionService,
                                          UserService userService) {
        this.subscriptionService = subscriptionService;
        this.userService = userService;
    }

    @GetMapping("/subscription")
    public String listPending(Model model){
        User current = userService.getCurrentUser();
        if (current == null || current.getUserType() != UserType.ADMIN) {
            log.error("Pending subscriptions inaccessible for unauthorized or unauthenticated users");
            return "redirect:/error/403";
        }

        log.info("Pending subscriptions fetched by admin");
        List<Subscription> pending = subscriptionService.findIsPaidFalse();
        model.addAttribute("subscriptions", pending);
        return "admin/subscription";
    }

    @PostMapping("/subscription/{id}/confirm")
    public String confirm(@PathVariable("id") Long id){
        User current = userService.getCurrentUser();
        if (current == null || current.getUserType() != UserType.ADMIN) {
            log.error("Unauthorized or unauthenticated users cannot approve subscriptions");
            return "redirect:/error/403";
        }

        log.info("Subscription of '{}' confirmed", current.getUsername());
        Subscription subscription = subscriptionService.findById(id);
        subscription.setPaid(true);
        subscriptionService.modifyStatus(subscription);
        return "redirect:/admin/subscription";
    }
}
