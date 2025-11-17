package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.Achievements;
import be.kdg.integration3.pawth.domain.database.UserAchievements;
import be.kdg.integration3.pawth.domain.database.UserProfile;
import be.kdg.integration3.pawth.repository.AchievementsRepository;
import be.kdg.integration3.pawth.repository.UserAchievementsRepository;
import be.kdg.integration3.pawth.repository.WalkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

@Service
public class AchievementsWalksImpl implements AchievementsWalksService {

    private final AchievementsRepository achievementsRepository;
    private final UserAchievementsRepository userAchievementRepository;
    private final WalkRepository walkRepository;

    public AchievementsWalksImpl(AchievementsRepository achievementsRepository,
                                 UserAchievementsRepository userAchievementRepository,
                                 WalkRepository walkRepository) {
        this.achievementsRepository = achievementsRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.walkRepository = walkRepository;
    }

    @Transactional
    public void unlockWalkAchievements(UserProfile user) {
        List<Integer> thresholds = Arrays.asList(10, 25, 50, 100, 250, 500, 1000);

        long walkCount = walkRepository.countByUserId(user.getId());

        for (Integer threshold : thresholds) {
            boolean alreadyUnlocked = userAchievementRepository.existsByUserIdAndAchievementId(user.getId(), threshold);
            if (walkCount >= threshold && !alreadyUnlocked) {
                Achievements achievement = achievementsRepository.findById(threshold)
                        .orElseThrow(() -> new IllegalStateException("Achievement " + threshold + " not found"));

                UserAchievements ua = new UserAchievements();
                ua.setUser(user);
                ua.setAchievement(achievement);
                ua.setUnlockedAt(LocalDateTime.now());

                userAchievementRepository.save(ua);
            }
        }
    }
}
