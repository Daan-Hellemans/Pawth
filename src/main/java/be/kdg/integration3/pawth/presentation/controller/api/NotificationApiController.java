package be.kdg.integration3.pawth.presentation.controller.api;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.preferences.NotificationService;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Slf4j
@RestController
@RequestMapping("/api/reminders")
@PawthTiersApplied
public class NotificationApiController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationApiController(NotificationService notificationService,
                                    UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping("/latest")
    public ResponseEntity<String> latestReminder() {
        User user = userService.getCurrentUser();

        return notificationService.getLatestReminder(user.getId())
                .map(message -> {
                    notificationService.clearLatestReminder(user.getId());
                    log.debug("Retrieved and cleared reminder for user: {}", user.getId());
                    return ResponseEntity.ok(message);
                })
                .orElseGet(() -> ResponseEntity.noContent().build());
    }
}
