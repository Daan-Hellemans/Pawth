package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.record.ActivityRecord;
import be.kdg.integration3.pawth.domain.record.UsersRecord;

import java.util.List;

public interface UserbaseService {
    List<UsersRecord> getLatestUsersRecords();
    List<ActivityRecord> getLatestActivityRecords();
}