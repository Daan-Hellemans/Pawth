package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.record.ActivityRecord;
import be.kdg.integration3.pawth.domain.record.UsersRecord;
import be.kdg.integration3.pawth.repository.adminstats.ActivityRecordRepository;
import be.kdg.integration3.pawth.repository.adminstats.UsersRecordRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
@RequiredArgsConstructor
public class UserbaseServiceImpl implements UserbaseService {

    private final UsersRecordRepository usersRecordRepository;
    private final ActivityRecordRepository activityRecordRepository;

    @Override
    public List<UsersRecord> getLatestUsersRecords() {
        return usersRecordRepository.findTop18ByOrderByCapturedOnDesc();
    }

    @Override
    public List<ActivityRecord> getLatestActivityRecords() {
        return activityRecordRepository.findTop18ByOrderByCapturedOnDesc();
    }

}