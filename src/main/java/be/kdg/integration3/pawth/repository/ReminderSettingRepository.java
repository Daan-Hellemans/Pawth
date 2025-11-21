package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReminderSettingRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findAllByEnabledTrue();
    Optional<Reminder> findByUserId(Long userId);

}
