package be.kdg.integration3.pawth.presentation.controller.user;

import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.users.UserPreferencesForm;
import be.kdg.integration3.pawth.service.preferences.PreferencesService;
import be.kdg.integration3.pawth.service.users.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;

@Slf4j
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

        if (Boolean.TRUE.equals(remindersEnabledParam)) {
            model.addAttribute("remindersJustEnabled", true);
        }

        log.info("User preferences fetched");

        return "users/user-preferences";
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
            return "users/user-preferences";
        }

        log.info("User preferences saved/updated");

        UserPreferences currentPrefs = userService.getCurrentUser().getPreferences();
        boolean wasEnabledBefore = currentPrefs != null && Boolean.TRUE.equals(currentPrefs.getRemindersEnabled());

        UserPreferences updated = form.toEntity();
        preferencesService.updateUserPreferences(updated);

        boolean isEnabledNow = Boolean.TRUE.equals(updated.getRemindersEnabled());

        if (!wasEnabledBefore && isEnabledNow) {
            log.info("... and redirected with reminders");
            return "redirect:/preferences?success=true&remindersEnabled=true";
        } else {
            return "redirect:/preferences?success=true";
        }
    }
}
