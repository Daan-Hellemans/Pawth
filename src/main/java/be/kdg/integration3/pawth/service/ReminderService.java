package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.ReminderSetting;
import be.kdg.integration3.pawth.repository.ReminderSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.util.List;

@Service
public class ReminderService {
    @Autowired
    private ReminderSettingRepository reminderRepo;
    @Autowired
    private NotificationService notificationService;

    @Scheduled(cron = "0 0 * * * *") // Run hourly
    public void sendReminders() {
        List<ReminderSetting> settings = reminderRepo.findAllByEnabledTrue();
        LocalTime now = LocalTime.now();
        for (ReminderSetting setting : settings) {
            if (Boolean.TRUE.equals(setting.getEnabled()) &&
                    now.equals(setting.getReminderTime())) {
                notificationService.sendReminder(setting.getUserId(), "Time to walk your dog!");
            }
        }
    }
}

