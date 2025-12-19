package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.presentation.viewmodel.users.SignupForm;
import be.kdg.integration3.pawth.service.users.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Slf4j
@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(
            Model model,
            @RequestParam(value = "error", required = false) String error) {

        if (!model.containsAttribute("signupForm")) {
            model.addAttribute("signupForm", new SignupForm());
        }

        if (error != null) {
            model.addAttribute("loginError", true);
            model.addAttribute("loginErrorMessage", "Invalid username or password");
        }

        log.info("User fetched login page");

        return "login";
    }


    @PostMapping("/signup")
    public String signup(
            @Valid @ModelAttribute("signupForm") SignupForm form,
            BindingResult result,
            Model model) {

        if (!form.getPassword().equals(form.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.passwordConfirm", "Passwords do not match");
        }

        if (userService.existsByUsername(form.getUsername())) {
            result.rejectValue("username", "error.username", "Username already taken");
        }

        if (userService.existsByEmail(form.getEmail())) {
            result.rejectValue("email", "error.email", "Email already registered");
        }

        if (result.hasErrors()) {
            model.addAttribute("loginError", false);
            model.addAttribute("signupSuccess", false);
            return "login";
        }

        userService.registerUser(
                form.getUsername(),
                form.getEmail(),
                form.getPassword(),
                form.getUsername(),
                "Europe/Brussels"
        );

        model.addAttribute("signupSuccess", true);
        model.addAttribute("signupForm", new SignupForm());

        log.info("User signed up as '{}'", form.getUsername());

        return "login";
    }

}
