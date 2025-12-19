package be.kdg.integration3.pawth;

import be.kdg.integration3.pawth.domain.badge.Achievement;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.reminder.Reminder;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.user.User;
import be.kdg.integration3.pawth.repository.ReminderRepository;
import be.kdg.integration3.pawth.repository.achievements.AchievementsRepository;
import be.kdg.integration3.pawth.repository.achievements.EarnedBadgeRepository;
import be.kdg.integration3.pawth.repository.achievements.WalkRepository;
import be.kdg.integration3.pawth.service.achievements.AchievementsMonthlyImpl;
import be.kdg.integration3.pawth.service.tier.TierService;
import io.cucumber.java.en.*;
import org.mockito.Mockito;

import java.time.LocalDateTime;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

import static org.mockito.Mockito.*;


public class AchievementMonthlySteps {

    private AchievementsRepository achievementRepository;
    private EarnedBadgeRepository earnedBadgeRepository;
    private WalkRepository walkRepository;
    private TierService tierService;
    private ReminderRepository reminderRepository;
    private AchievementsMonthlyImpl achievementsMonthly;

    private User user;
    private Achievement achievement;

    @Given("a user with ID {int} and reminders enabled")
    public void aUserWithIDAndRemindersEnabled(int userId) {
        user = new User();
        user.setId((long) userId);
        user.setPreferences(new be.kdg.integration3.pawth.domain.preferences.UserPreferences());
        user.getPreferences().setRemindersEnabled(true);
    }

    @Given("the user has walked routes in January 2025")
    public void theUserHasWalkedRoutesInJanuary() {
        WalkedRoute walk = new WalkedRoute();
        walk.setStartedAt(LocalDateTime.of(2025, 1, 10, 10, 0));
        walkRepository = mock(WalkRepository.class);
        when(walkRepository.findByUserId(user.getId())).thenReturn(List.of(walk));
    }

    @Given("there is an achievement for January 2025")
    public void thereIsAnAchievementForJanuary() {
        achievementRepository = mock(AchievementsRepository.class);
        achievement = new Achievement();
        achievement.setId(1L);
        achievement.setDescription("January 2025 Achievement");
        when(achievementRepository.findByPeriod(YearMonth.of(2025, 1)))
                .thenReturn(Optional.of(achievement));
    }

    @Given("the tier does not allow badges")
    public void theTierDoesNotAllowBadges() {
        tierService = mock(TierService.class);
        when(tierService.getCurrentTier()).thenReturn(new be.kdg.integration3.pawth.domain.subscription.Tier());
    }
    @Given("the user is in Tier {int}")
    public void theUserIsInTier(int tierLevel) {
        tierService = mock(TierService.class);
        boolean hasBadges = tierLevel == 3;
        boolean hasReminders = true;

        be.kdg.integration3.pawth.domain.subscription.Tier tier = new be.kdg.integration3.pawth.domain.subscription.Tier();
        tier.setHasBadges(hasBadges);
        tier.setHasReminders(hasReminders);
        tier.setId((long) tierLevel);

        when(tierService.getCurrentTier()).thenReturn(tier);
    }


    @Given("the user has already earned the January 2025 achievement")
    public void theUserHasAlreadyEarnedAchievement() {
        earnedBadgeRepository = mock(EarnedBadgeRepository.class);
        when(earnedBadgeRepository.existsByUserIdAndBadgeId(user.getId(), 1L)).thenReturn(true);
    }

    @When("I unlock monthly walk achievements for the user")
    public void iUnlockMonthlyWalkAchievementsForTheUser() {
        if (achievementRepository == null) achievementRepository = mock(AchievementsRepository.class);
        if (earnedBadgeRepository == null) earnedBadgeRepository = mock(EarnedBadgeRepository.class);
        if (walkRepository == null) walkRepository = mock(WalkRepository.class);
        if (tierService == null) {
            tierService = mock(TierService.class);
            when(tierService.getCurrentTier()).thenReturn(new be.kdg.integration3.pawth.domain.subscription.Tier());
        }
        if (reminderRepository == null) reminderRepository = mock(ReminderRepository.class);

        achievementsMonthly = new AchievementsMonthlyImpl(
                achievementRepository,
                earnedBadgeRepository,
                walkRepository,
                tierService,
                reminderRepository
        );

        achievementsMonthly.unlockMonthlyWalkAchievements(user);
    }

    @Then("the user should earn the monthly badge")
    public void theUserShouldEarnTheMonthlyBadge() {
        verify(earnedBadgeRepository, times(1)).save(any(EarnedBadge.class));
    }

    @Then("a reminder should be created for the user")
    public void aReminderShouldBeCreatedForTheUser() {
        verify(reminderRepository, times(1)).save(any(Reminder.class));
    }

    @Then("no badges should be earned")
    public void noBadgesShouldBeEarned() {
        verify(earnedBadgeRepository, never()).save(any(EarnedBadge.class));
    }

    @Then("no reminders should be created")
    public void noRemindersShouldBeCreated() {
        verify(reminderRepository, never()).save(any(Reminder.class));
    }

    @Then("no new badges should be created")
    public void noNewBadgesShouldBeCreated() {
        verify(earnedBadgeRepository, never()).save(any(EarnedBadge.class));
    }

    @Then("no new reminders should be created")
    public void noNewRemindersShouldBeCreated() {
        verify(reminderRepository, never()).save(any(Reminder.class));
    }
}
