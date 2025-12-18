package be.kdg.integration3.pawth.service.achievements;

import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.achievements.AchievementsRepository;
import be.kdg.integration3.pawth.repository.achievements.EarnedBadgeRepository;
import be.kdg.integration3.pawth.repository.achievements.WalkRepository;
import be.kdg.integration3.pawth.service.tier.TierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class AchievementsWalksImpl implements AchievementsWalksService {
    private final AchievementsRepository achievementRepository;
    private final EarnedBadgeRepository earnedBadgeRepository;
    private final WalkRepository walkRepository;
    private final TierService tierService;

    public AchievementsWalksImpl(AchievementsRepository achievementRepository,
                                 EarnedBadgeRepository earnedBadgeRepository,
                                 WalkRepository walkRepository, TierService tierService) {
        this.achievementRepository = achievementRepository;
        this.earnedBadgeRepository = earnedBadgeRepository;
        this.walkRepository = walkRepository;
        this.tierService = tierService;
    }

    @Transactional
    public void unlockWalkAchievements(User user) {
        if (!tierService.getCurrentTier().isHasBadges()) return;

        long totalWalks = walkRepository.countByUserId(user.getId());

        List<Achievement> walkAchievements = achievementRepository.findAllByPeriodYear(String.valueOf(9999));

        for (Achievement achievement : walkAchievements) {
            boolean alreadyUnlocked =
                    earnedBadgeRepository.existsByUserIdAndBadgeId(user.getId(), achievement.getId());
            if (totalWalks >= achievement.getWalksRequired() && !alreadyUnlocked) {
                EarnedBadge earnedBadge = new EarnedBadge();
                earnedBadge.setUser(user);
                earnedBadge.setBadge(achievement);
                earnedBadgeRepository.save(earnedBadge);
            }
        }
    }
}
