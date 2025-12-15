package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findAllByUserIdAndIsSentFalse(Long userId);
}
