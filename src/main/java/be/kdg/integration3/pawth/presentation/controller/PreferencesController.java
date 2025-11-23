package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.service.PreferencesService;
import be.kdg.integration3.pawth.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Controller
@RequiredArgsConstructor
@RequestMapping("/profile/preferences")
public class PreferencesController {

    private final PreferencesService preferencesService;
    private final UserService userService;

    @GetMapping
    public String showPreferences(Model model) {
        User user = userService.getCurrentUser();
        model.addAttribute("preferences", user.getPreferences());
        return "user-preferences";
    }

    @PostMapping
    public String savePreferences(@Valid @ModelAttribute("preferences") UserPreferences prefs,
                                  BindingResult result,
                                  Model model) {

        if (result.hasErrors()) {
            return "user-preferences";
        }

        preferencesService.updateUserPreferences(prefs);

        model.addAttribute("success", true);
        return "user-preferences";
    }
}
