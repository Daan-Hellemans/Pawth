package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.UserRepository;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReminderService {

    private final NotificationService notificationService;
    private final UserRepository userRepository;

    public ReminderService(NotificationService notificationService,
                           UserRepository userRepository) {
        this.notificationService = notificationService;
        this.userRepository = userRepository;
    }

    // Every minute
    @Scheduled(cron = "0 * * * * *")
    public void sendReminders() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);
        System.out.println("sendReminders tick at " + now);

        List<User> users = userRepository.findAllWithReminderAt(now);
        System.out.println("Users found for reminder at " + now + ": " + users.size());

        for (User user : users) {
            if (user.getPreferences() == null || !user.getPreferences().isRemindersActive()) {
                System.out.println("Skipping user " + user.getId() + " (preferences inactive)");
                continue;
            }

            System.out.println("Sending reminder to user " + user.getId());
            notificationService.sendReminder(
                    user.getId(),
                    "Time to walk your dog!"
            );
        }
    }
}
