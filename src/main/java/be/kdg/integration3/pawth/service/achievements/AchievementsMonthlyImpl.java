package be.kdg.integration3.pawth.service.achievements;

import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.repository.achievements.AchievementsRepository;
import be.kdg.integration3.pawth.repository.achievements.EarnedBadgeRepository;
import be.kdg.integration3.pawth.repository.achievements.WalkRepository;
import be.kdg.integration3.pawth.service.tier.TierService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.YearMonth;
import java.util.List;

@Service
public class AchievementsMonthlyImpl implements AchievementsMonthlyService {

    private final AchievementsRepository achievementRepository;
    private final EarnedBadgeRepository earnedBadgeRepository;
    private final WalkRepository walkRepository;
    private final TierService tierService;

    public AchievementsMonthlyImpl(AchievementsRepository achievementRepository,
                                   EarnedBadgeRepository earnedBadgeRepository,
                                   WalkRepository walkRepository, TierService tierService) {
        this.achievementRepository = achievementRepository;
        this.earnedBadgeRepository = earnedBadgeRepository;
        this.walkRepository = walkRepository;
        this.tierService = tierService;
    }

    @Transactional
    public void unlockMonthlyWalkAchievements(User user) {
        if (!tierService.getCurrentTier().isHasBadges()) return;

        List<WalkedRoute> walks = walkRepository.findByUserId(user.getId());

        walks.stream()
                .map(w -> YearMonth.from(w.getStartedAt()))
                .distinct()
                .forEach(month -> unlockMonthForUser(user, month));
    }

    private void unlockMonthForUser(User user, YearMonth month) {
        Achievement achievement = achievementRepository.findByPeriod(month)
                .orElse(null);
        if (achievement == null) return;
        boolean alreadyUnlocked =
                earnedBadgeRepository.existsByUserIdAndBadgeId(user.getId(), achievement.getId());
        if (alreadyUnlocked) return;
        EarnedBadge badge = new EarnedBadge();
        badge.setUser(user);
        badge.setBadge(achievement);
        earnedBadgeRepository.save(badge);
    }
}
