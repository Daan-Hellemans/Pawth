package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import be.kdg.integration3.pawth.repository.ReminderSettingRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class ReminderService {

    private final ReminderSettingRepository reminderRepo;
    private final NotificationService notificationService;

    public ReminderService(ReminderSettingRepository reminderRepo, NotificationService notificationService) {
        this.reminderRepo = reminderRepo;
        this.notificationService = notificationService;
    }

    @Scheduled(cron = "0 0 * * * *") // Run hourly
    public void sendReminders() {
        List<Reminder> settings = reminderRepo.findAllByIsSentTrue();
        LocalTime now = LocalTime.now();
        for (Reminder setting : settings) {
            if (Boolean.TRUE.equals(setting.getIsSent()) &&
                    now.equals(setting.getReminderTime())) {
                notificationService.sendReminder(setting.getUser().getId(), "Time to walk your dog!");
            }
        }
    }
}

