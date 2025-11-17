package be.kdg.integration3.pawth.service.achievements;

import be.kdg.integration3.pawth.domain.database.User;

public interface AchievementsMonthlyService {
    void unlockMonthlyWalkAchievements(User user);
}
