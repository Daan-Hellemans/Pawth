package be.kdg.integration3.pawth.presentation.controller.user;

import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.config.component.tier.PawthTiersApplied;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.presentation.viewmodel.users.FullUserForm;
import be.kdg.integration3.pawth.service.users.UserService;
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


        if (Boolean.TRUE.equals(remindersEnabledParam)) {
            model.addAttribute("remindersJustEnabled", true);
        }

        log.info("Fetched user profile");

        return "users/user";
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

            return "users/user";
        }

        UserPreferences existingPrefs = userService.getCurrentUser().getPreferences();
        boolean wasEnabledBefore = existingPrefs != null && Boolean.TRUE.equals(existingPrefs.getRemindersEnabled());
        boolean isEnabledNow = Boolean.TRUE.equals(form.getRemindersEnabled());


        userService.updateUserProfile(form);

        log.info("User edited their profile");

        if (!wasEnabledBefore && isEnabledNow) {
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
        log.info("Requested a random name");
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

    @GetMapping("/{userId}/achievements/{achievementId}")
    public String showUserAchievement(@PathVariable("userId") Long userId,
                                     @PathVariable("achievementId") Long achievementId,
                                     Model model) {
        User user = userService.findById(userId);
        if (user == null) {
            return "redirect:/error/404";
        }

        EarnedBadge earnedBadge = userService.getEarnedBadge(userId, achievementId);
        if (earnedBadge == null) {
            return "redirect:/error/404";
        }

        model.addAttribute("user", user);
        model.addAttribute("earnedBadge", earnedBadge);
        model.addAttribute("achievement", earnedBadge.getBadge());

        log.info("User requested earned badge page for #{}", earnedBadge.getId());

        return "share-badge";
    }
}
