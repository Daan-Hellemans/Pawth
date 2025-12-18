package be.kdg.integration3.pawth.service.preferences;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.ReminderRepository;
import be.kdg.integration3.pawth.repository.UserRepository;
import be.kdg.integration3.pawth.service.users.UserService;
import jakarta.transaction.Transactional;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class ReminderServiceImpl implements ReminderService {

    private final NotificationService notificationService;
    private final UserService userService;
    private final UserRepository userRepository;
    private final ReminderRepository reminderRepository;

    public ReminderServiceImpl(NotificationService notificationService,
                               UserService userService,
                               UserRepository userRepository,
                               ReminderRepository reminderRepository) {
        this.notificationService = notificationService;
        this.userService = userService;
        this.userRepository = userRepository;
        this.reminderRepository = reminderRepository;
    }

    @Override
    @Scheduled(cron = "0 * * * * *")
    public void sendReminders() {
        LocalTime now = LocalTime.now().truncatedTo(ChronoUnit.MINUTES);

        List<User> users = userRepository.findAllWithReminderAt(now);

        for (User user : users) {
            if (user.getPreferences() == null || !user.getPreferences().isRemindersActive()) {
                continue;
            }

            notificationService.sendReminder(
                    user.getId(),
                    "Time to walk your dog!"
            );
        }
    }

    @Override
    @Transactional
    public void sendNotifications() {
        try {
            Long id = userService.getCurrentUser().getId();
            List<Reminder> reminders = reminderRepository.findAllByUserIdAndIsSentFalse(id);
            for (Reminder reminder : reminders) {
                notificationService.sendReminder(id, reminder.getHeading() + " " + reminder.getContent());
                reminder.setIsSent(true);
                reminderRepository.save(reminder);
            }
        } catch (NullPointerException npe) { /* skip unauthenticated */ }
    }

}
