package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.UserProfile;

public interface AchievementsWalksService {
    void unlockWalkAchievements(UserProfile user);
}