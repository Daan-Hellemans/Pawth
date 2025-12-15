package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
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
@PawthTiersApplied
public class PreferencesController {

    private final PreferencesService preferencesService;
    private final UserService userService;

    @GetMapping
    public String showPreferences(
            @RequestParam(value = "success", required = false) Boolean success,
            @RequestParam(value = "remindersEnabled", required = false) Boolean remindersEnabledParam,
            Model model
    ) {
        UserPreferences prefs = preferencesService.getUserPreferences();

        UserPreferencesForm form = new UserPreferencesForm();
        form.loadFromEntity(prefs);
        model.addAttribute("preferencesForm", form);

        if (Boolean.TRUE.equals(success)) {
            model.addAttribute("success", true);
        }

        boolean remindersEnabled =
                prefs != null && Boolean.TRUE.equals(prefs.getRemindersEnabled());
        model.addAttribute("remindersEnabled", remindersEnabled);

        // Only true immediately after enabling reminders via redirect
        if (Boolean.TRUE.equals(remindersEnabledParam)) {
            model.addAttribute("remindersJustEnabled", true);
        }

        return "user-preferences";
    }

    @PostMapping
    public String savePreferences(
            @Valid @ModelAttribute("preferencesForm") UserPreferencesForm form,
            BindingResult result,
            Model model
    ) {
        if (Boolean.TRUE.equals(form.getRemindersEnabled()) && form.getReminderTime() == null) {
            result.rejectValue("reminderTime", "required.reminderTime",
                    "Reminder time is required when reminders are enabled.");
        }

        if (result.hasErrors()) {
            return "user-preferences";
        }

        UserPreferences currentPrefs = userService.getCurrentUser().getPreferences();
        boolean wasEnabledBefore = currentPrefs != null && Boolean.TRUE.equals(currentPrefs.getRemindersEnabled());

        UserPreferences updated = form.toEntity();
        preferencesService.updateUserPreferences(updated);

        boolean isEnabledNow = Boolean.TRUE.equals(updated.getRemindersEnabled());

        if (!wasEnabledBefore && isEnabledNow) {
            // Just turned reminders ON: show success + one-time browser notification
            return "redirect:/preferences?success=true&remindersEnabled=true";
        } else {
            // Normal save, no special notification
            return "redirect:/preferences?success=true";
        }
    }
}
