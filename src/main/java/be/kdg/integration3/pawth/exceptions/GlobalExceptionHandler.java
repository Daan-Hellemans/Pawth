package be.kdg.integration3.pawth.exceptions;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@Slf4j
@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex) {
        log.warn("User not found! {}", ex.getMessage());
        return "redirect:/auth/login";
    }

    @ExceptionHandler(UsernameTakenException.class)
    public String handleUsernameExists(
            UsernameTakenException ex,
            Model model
    ) {
        log.warn("Username already taken! {}", ex.getMessage());
        model.addAttribute("signupError", true);
        model.addAttribute("signupErrorMessage", ex.getMessage());
        return "login";
    }

    @ExceptionHandler(EmailTakenException.class)
    public String handleEmailExists(
            EmailTakenException ex,
            Model model
    ) {
        log.warn("Email already taken! {}", ex.getMessage());
        model.addAttribute("signupError", true);
        model.addAttribute("signupErrorMessage", ex.getMessage());
        return "login";
    }

    @ExceptionHandler(RouteGenerationException.class)
    public String handleRouteGenerationFailed(
            RouteGenerationException ex,
            Model model) {
        model.addAttribute("routeError", true);
        model.addAttribute("routeErrorMessage", ex.getMessage());
        return "route-distance-form";
    }
}
