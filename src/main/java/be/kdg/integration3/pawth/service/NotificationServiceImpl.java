package be.kdg.integration3.pawth.service;

import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Service
public class NotificationServiceImpl implements NotificationService {

    private final Map<Long, String> latestReminderByUser = new ConcurrentHashMap<>();

    @Override
    public void sendReminder(Long userId, String message) {
        latestReminderByUser.put(userId, message);
        System.out.println("Stored reminder for user " + userId + ": " + message);
    }

    @Override
    public Optional<String> getLatestReminder(Long userId) {
        String value = latestReminderByUser.get(userId);
        System.out.println("Fetching reminder for user " + userId + " -> " + value);
        return Optional.ofNullable(value);
    }

    @Override
    public void clearLatestReminder(Long userId) {
        latestReminderByUser.remove(userId);
        System.out.println("Cleared reminder for user " + userId);
    }
}
