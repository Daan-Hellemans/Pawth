package be.kdg.integration3.pawth.service;

import be.kdg.integration3.pawth.domain.database.Achievements;
import be.kdg.integration3.pawth.domain.database.UserAchievements;
import be.kdg.integration3.pawth.domain.database.UserProfile;
import be.kdg.integration3.pawth.domain.database.Route;
import be.kdg.integration3.pawth.repository.AchievementsRepository;
import be.kdg.integration3.pawth.repository.UserAchievementsRepository;
import be.kdg.integration3.pawth.repository.WalkRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.Month;
import java.util.List;
import java.util.Map;

import static java.util.Map.entry;

@Service
public class AchievementsMonthlyImpl implements AchievementsMonthlyService {

    private final AchievementsRepository achievementsRepository;
    private final UserAchievementsRepository userAchievementRepository;
    private final WalkRepository walkRepository;

    public AchievementsMonthlyImpl(AchievementsRepository achievementsRepository,
                                          UserAchievementsRepository userAchievementRepository,
                                          WalkRepository walkRepository) {
        this.achievementsRepository = achievementsRepository;
        this.userAchievementRepository = userAchievementRepository;
        this.walkRepository = walkRepository;
    }

    /**
     * Unlocks a monthly achievement for every month the user walked in.
     * The mapping is Month -> Achievement ID (adjust IDs in DB accordingly)
     */
    @Transactional
    public void unlockMonthlyWalkAchievements(UserProfile user) {
        // Fetch all walks for the user
        List<Route> walks = walkRepository.findByUserId(user.getId());

        Map<Month, Integer> monthAchievementMap = Map.ofEntries(
                entry(Month.JANUARY, 101),
                entry(Month.FEBRUARY, 102),
                entry(Month.MARCH, 103),
                entry(Month.APRIL, 104),
                entry(Month.MAY, 105),
                entry(Month.JUNE, 106),
                entry(Month.JULY, 107),
                entry(Month.AUGUST, 108),
                entry(Month.SEPTEMBER, 109),
                entry(Month.OCTOBER, 110),
                entry(Month.NOVEMBER, 111),
                entry(Month.DECEMBER, 112)
        );

        for (Route walk : walks) {
            Month month = walk.getStartedAt().getMonth();
            Integer achievementId = monthAchievementMap.get(month);

            if (achievementId == null) continue;

            boolean alreadyUnlocked = userAchievementRepository.existsByUserIdAndAchievementId(user.getId(), achievementId);
            if (alreadyUnlocked) continue;

            Achievements achievement = achievementsRepository.findById(achievementId)
                    .orElseThrow(() -> new IllegalStateException("Achievement " + achievementId + " not found"));

            UserAchievements ua = new UserAchievements();
            ua.setUser(user);
            ua.setAchievement(achievement);
            ua.setUnlockedAt(LocalDateTime.now());

            userAchievementRepository.save(ua);
        }
    }
}
