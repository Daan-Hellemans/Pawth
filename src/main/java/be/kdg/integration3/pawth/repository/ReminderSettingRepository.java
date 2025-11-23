package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ReminderSettingRepository extends JpaRepository<Reminder, Long> {
    List<Reminder> findAllByIsSentTrue();
    Optional<Reminder> findByUserId(Long userId);

}
