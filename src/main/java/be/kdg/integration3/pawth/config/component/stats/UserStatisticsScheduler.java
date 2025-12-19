package be.kdg.integration3.pawth.config.component.stats;

import be.kdg.integration3.pawth.domain.record.ActivityRecord;
import be.kdg.integration3.pawth.domain.record.UsersRecord;
import be.kdg.integration3.pawth.repository.adminstats.ActivityRecordRepository;
import be.kdg.integration3.pawth.repository.UserRepository;
import be.kdg.integration3.pawth.repository.adminstats.UsersRecordRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;
import java.time.LocalDateTime;

@Component
@RequiredArgsConstructor
public class UserStatisticsScheduler {

    private final UserRepository userRepository;
    private final ActivityRecordRepository activityRecordRepository;
    private final UsersRecordRepository usersRecordRepository;

    @Scheduled(cron = "0 0 */2 * * *")
    @Transactional
    public void recordUserActivity() {
        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        ActivityRecord activityRecord = new ActivityRecord();
        activityRecord.setCapturedOn(now);
        activityRecord.setUsersAmount((int) userRepository.countByIsActiveTrue());
        activityRecordRepository.save(activityRecord);
        userRepository.setAllUsersInactive();
    }

    @Scheduled(cron = "0 0 0 * * MON")
    @Transactional
    public void recordWeeklyUsers() {
        LocalDateTime now = LocalDateTime.now().withMinute(0).withSecond(0).withNano(0);
        UsersRecord usersRecord = new UsersRecord();
        usersRecord.setCapturedOn(now);
        usersRecord.setUsersAmount((int) userRepository.count());
        usersRecordRepository.save(usersRecord);
    }
}