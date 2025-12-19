package be.kdg.integration3.pawth.exceptions;


import lombok.extern.slf4j.Slf4j;
import org.springframework.ui.Model;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.NoSuchElementException;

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
    @ExceptionHandler(NoSuchElementException.class)
    public String handleNoSuchElement(NoSuchElementException ex) {
        log.warn("Resource not found: {}", ex.getMessage());
        return "redirect:/error/404";
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public String handleIllegalArgument(IllegalArgumentException ex, Model model) {
        log.warn("Illegal argument: {}", ex.getMessage());
        model.addAttribute("error", ex.getMessage());
        return "error";
    }
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public String handleValidationErrors(MethodArgumentNotValidException ex, Model model) {
        String errorMessage = ex.getBindingResult().getFieldErrors().stream()
                .map(err -> err.getField() + ": " + err.getDefaultMessage())
                .reduce("", (a,b) -> a + "; " + b);
        log.warn("Validation error: {}", errorMessage);
        model.addAttribute("signupError", true);
        model.addAttribute("signupErrorMessage", errorMessage);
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
