package be.kdg.integration3.pawth.service.preferences;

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
    }

    @Override
    public Optional<String> getLatestReminder(Long userId) {
        String value = latestReminderByUser.get(userId);
        return Optional.ofNullable(value);
    }

    @Override
    public void clearLatestReminder(Long userId) {
        latestReminderByUser.remove(userId);
    }
}

