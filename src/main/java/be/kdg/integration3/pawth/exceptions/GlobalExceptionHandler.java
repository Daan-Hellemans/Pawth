package be.kdg.integration3.pawth.exceptions;


import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;


@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(UserNotFoundException.class)
    public String handleUserNotFound(UserNotFoundException ex) {
        return "redirect:/auth/login";
    }

    @ExceptionHandler(UsernameTakenException.class)
    public String handleUsernameExists(
            UsernameTakenException ex,
            Model model
    ) {
        model.addAttribute("signupError", true);
        model.addAttribute("signupErrorMessage", ex.getMessage());
        return "login";
    }

    @ExceptionHandler(EmailTakenException.class)
    public String handleEmailExists(
            EmailTakenException ex,
            Model model
    ) {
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
