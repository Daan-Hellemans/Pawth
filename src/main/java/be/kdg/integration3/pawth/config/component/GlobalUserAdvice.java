package be.kdg.integration3.pawth.config.component;

import be.kdg.integration3.pawth.domain.user.UserType;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@Slf4j
@ControllerAdvice
@RequiredArgsConstructor
public class GlobalUserAdvice {

    private final UserService userService;

    @ModelAttribute("userType")
    public UserType putUserType() {
        try {
            return userService.getCurrentUser().getUserType();
        } catch (Exception e) {
            log.warn("Careful, tried to get user type, on unauthenticated user!");
            return null;
        }
    }

}
