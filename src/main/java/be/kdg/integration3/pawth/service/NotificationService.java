package be.kdg.integration3.pawth.service;

import java.util.Optional;

public interface NotificationService {
    void sendReminder(Long userId, String message);

    Optional<String> getLatestReminder(Long userId);

    void clearLatestReminder(Long userId);
}
