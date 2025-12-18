package be.kdg.integration3.pawth.config.component;

import be.kdg.integration3.pawth.domain.user.UserType;
import be.kdg.integration3.pawth.service.users.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

@ControllerAdvice
@RequiredArgsConstructor
public class GlobalUserAdvice {

    private final UserService userService;

    @ModelAttribute("userType")
    public UserType putUserType() {
        try {
            return userService.getCurrentUser().getUserType();
        } catch (Exception e) {
            return null;
        }
    }

}
