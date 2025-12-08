package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.config.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.presentation.viewmodel.FullUserForm;
import be.kdg.integration3.pawth.service.UserService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.time.ZoneId;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Controller
@RequestMapping("/user")
@PawthTiersApplied
public class UserController {

    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public String fetchUserProfile(
            @RequestParam(value = "remindersEnabled", required = false) Boolean remindersEnabledParam,
            Model model
    ) {
        model.addAttribute("userForm", userService.getUserProfileAsForm());
        model.addAttribute("currentUser", userService.getCurrentUser());
        model.addAttribute("avatars", userService.getAvatarUrls());
        model.addAttribute("timezones", getEuropeanTimezones());

        System.out.println("fetchUserProfile remindersEnabledParam=" + remindersEnabledParam);

        if (Boolean.TRUE.equals(remindersEnabledParam)) {
            model.addAttribute("remindersJustEnabled", true);
        }

        return "user";
    }

    @PostMapping("/profile/edit")
    public String updateUserProfile(@Valid @ModelAttribute("userForm") FullUserForm form,
                                    BindingResult result,
                                    Model model) {

        if (form.getNewPassword() != null && !form.getNewPassword().isBlank()) {
            if (form.getNewPassword().length() < 8) {
                result.rejectValue("newPassword", "error.userForm", "Password must be at least 8 characters.");
            }
        }

        if (result.hasErrors()) {
            FullUserForm current = userService.getUserProfileAsForm();
            form.setProfilePictureUrl(current.getProfilePictureUrl());

            model.addAttribute("avatars", userService.getAvatarUrls());
            model.addAttribute("currentUser", userService.getCurrentUser());
            model.addAttribute("timezones", getEuropeanTimezones());
            model.addAttribute("userForm", form);

            return "user";
        }

        // Detect change from reminders disabled -> enabled
        UserPreferences existingPrefs = userService.getCurrentUser().getPreferences();
        boolean wasEnabledBefore = existingPrefs != null && Boolean.TRUE.equals(existingPrefs.getRemindersEnabled());
        boolean isEnabledNow = Boolean.TRUE.equals(form.getRemindersEnabled());

        System.out.println("updateUserProfile wasEnabledBefore=" + wasEnabledBefore + ", isEnabledNow=" + isEnabledNow);

        userService.updateUserProfile(form);

        if (!wasEnabledBefore && isEnabledNow) {
            System.out.println("Redirecting with remindersEnabled=true");
            return "redirect:/user/profile?remindersEnabled=true";
        }

        return "redirect:/user/profile";
    }

    @PostMapping("/profile/edit-avatar")
    public String updateUserAvatar(@RequestParam(value = "avatarUrl", required = false) String avatarUrl,
                                   @RequestParam(value = "customAvatar", required = false) MultipartFile customAvatar) {
        userService.updateProfilePicture(avatarUrl, customAvatar);
        return "redirect:/user/profile";
    }

    @PostMapping("/profile/regenerate-name")
    @ResponseBody
    public String regenerateRandomName() {
        return userService.regenerateRandomName();
    }

    private List<String> getEuropeanTimezones() {
        return ZoneId.getAvailableZoneIds().stream()
                .filter(z -> z.startsWith("Europe/"))
                .filter(z -> {
                    ZoneId zone = ZoneId.of(z);
                    return zone.getId().equals(z);
                })
                .sorted()
                .map(z -> z.replace("_", " "))
                .collect(Collectors.toList());
    }
}
