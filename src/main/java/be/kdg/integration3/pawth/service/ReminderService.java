package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.ReminderSettingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

@Service
public class ReminderService {

    private final ReminderSettingRepository reminderRepo;
    private final NotificationService notificationService;
    private final UserService userService;

    public ReminderService(ReminderSettingRepository reminderRepo,
                           NotificationService notificationService,
                           UserService userService) {
        this.reminderRepo = reminderRepo;
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @Scheduled(cron = "0 * * * * *")
    public void sendReminders() {
        User user = userService.getCurrentUser();
        if (user == null) {
            return;
        }

        UserPreferences prefs = user.getPreferences();

        if (prefs == null || !Boolean.TRUE.equals(prefs.getRemindersEnabled())) {
            return;
        }

        notificationService.sendReminder(
                user.getId(),
                "Time to walk your dog! (test reminder)"
        );
    }
}
