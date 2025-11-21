package be.kdg.integration3.pawth.service;

import org.springframework.stereotype.Service;

@Service
public class NotificationServiceImpl implements NotificationService {
    @Override
    public void sendReminder(Integer userId, String message) {
        System.out.println("Reminder for user " + userId + ": " + message);
    }
}
