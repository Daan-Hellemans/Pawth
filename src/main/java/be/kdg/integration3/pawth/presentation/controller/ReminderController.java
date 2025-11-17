package be.kdg.integration3.pawth.presentation.controller;

import be.kdg.integration3.pawth.domain.database.ReminderSetting;
import be.kdg.integration3.pawth.repository.ReminderSettingRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
public class ReminderController {
    @Autowired
    private ReminderSettingRepository reminderRepo;

    @GetMapping("/api/reminders/{userId}")
    public ReminderSetting getSetting(@PathVariable Long userId) {
        return reminderRepo.findById(userId).orElse(null);
    }

    @PostMapping("/api/reminders/{userId}/settings")
    public void updateSetting(@PathVariable Long userId, @RequestBody ReminderSetting setting) {
        reminderRepo.save(setting);
    }
}
