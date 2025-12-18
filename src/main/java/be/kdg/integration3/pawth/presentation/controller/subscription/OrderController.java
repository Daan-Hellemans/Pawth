package be.kdg.integration3.pawth.presentation.controller.subscription;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.order.Order;
import lombok.extern.slf4j.Slf4j;
import be.kdg.integration3.pawth.service.subscriptions.OrderService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import java.time.LocalDateTime;

@Slf4j
@Controller
@PawthTiersApplied
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @GetMapping("/order-station")
    public String showOrderForm(Model model) {
        Order order = new Order();
        order.setPaid(false);
        model.addAttribute("order", order);
        return "subscriptions/order";
    }

    @PostMapping("/order-station")
    public String submitOrder(@ModelAttribute("order") Order order) {
        order.setCreatedAt(LocalDateTime.now());
        order.setPaid(false);
        orderService.saveOrder(order);
        log.info("Weather station ordered by '{}'", order.getFullName());
        return "redirect:/order-confirmation";
    }

    @GetMapping("/order-confirmation")
    public String showOrderConfirmation() {
        return "subscriptions/order-confirmation";
    }

}
