package be.kdg.integration3.pawth.repository;

import be.kdg.integration3.pawth.domain.database.ReminderSetting;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface ReminderSettingRepository extends JpaRepository<ReminderSetting, Long> {
    List<ReminderSetting> findAllByEnabledTrue();
    Optional<ReminderSetting> findByUserId(Long userId);

}
