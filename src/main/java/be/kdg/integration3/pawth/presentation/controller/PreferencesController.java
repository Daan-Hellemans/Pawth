package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.viewmodel.UserPreferencesForm;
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
@RequestMapping("/preferences")
public class PreferencesController {

    private final PreferencesService preferencesService;
    private final UserService userService;

    @GetMapping
    public String showPreferences(Model model) {
        User user = userService.getCurrentUser();
        UserPreferences prefs = user.getPreferences();

        UserPreferencesForm form = new UserPreferencesForm();
        form.loadFromEntity(prefs);

        model.addAttribute("preferencesForm", form);
        return "user-preferences";
    }


    @PostMapping
    public String savePreferences(
            @Valid @ModelAttribute("preferencesForm") UserPreferencesForm form,
            BindingResult result,
            Model model
    ) {

        if (Boolean.TRUE.equals(form.getRemindersEnabled()) && form.getReminderTime() == null) {
            result.rejectValue("reminderTime", "required.reminderTime", "Reminder time is required when reminders are enabled.");
        }

        if (result.hasErrors()) {
            return "user-preferences";
        }

        UserPreferences updated = form.toEntity();
        preferencesService.updateUserPreferences(updated);

        model.addAttribute("success", true);

        form.loadFromEntity(userService.getCurrentUser().getPreferences());
        return "user-preferences";
    }
}
