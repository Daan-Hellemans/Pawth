//package be.kdg.integration3.pawth.presentation.controller;
//
//import be.kdg.integration3.pawth.domain.reminder.Reminder;
//import be.kdg.integration3.pawth.repository.ReminderSettingRepository;
//import org.springframework.web.bind.annotation.*;
//
//@RestController
//public class ReminderController {
//
//    private final ReminderSettingRepository reminderRepo;
//
//    public ReminderController(ReminderSettingRepository reminderRepo) {
//        this.reminderRepo = reminderRepo;
//    }
//
//    @GetMapping("/api/reminders/{userId}")
//    public Reminder getSetting(@PathVariable("userId") Long userId) {
//        return reminderRepo.findById(userId).orElse(null);
//    }
//
//    @PostMapping("/api/reminders/{userId}/settings")
//    public void updateSetting(@PathVariable("userId") Long userId, @RequestBody Reminder setting) {
//        reminderRepo.save(setting);
//    }
//}
