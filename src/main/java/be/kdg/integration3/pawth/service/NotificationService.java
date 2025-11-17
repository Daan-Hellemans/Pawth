package be.kdg.integration3.pawth.service;

public interface NotificationService {
    void sendReminder(Long userId, String message);
}
