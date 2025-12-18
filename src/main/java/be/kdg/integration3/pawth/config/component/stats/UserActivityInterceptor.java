package be.kdg.integration3.pawth.config.component.stats;

import be.kdg.integration3.pawth.service.ReminderService;
import be.kdg.integration3.pawth.service.UserService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

@Component
@RequiredArgsConstructor
public class UserActivityInterceptor implements HandlerInterceptor {

    private final UserService userService;
    private final ReminderService reminderService;

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        userService.setCurrentUserActive();
        reminderService.sendNotifications();
        return true;
    }

}