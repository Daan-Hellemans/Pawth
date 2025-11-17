package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_achievements")
public class UserAchievements {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @MapsId("userId")
    private UserProfile user;

    @ManyToOne
    @MapsId("achievementId")
    private Achievements achievement;

    @Column(name = "unlocked_at", nullable = false)
    private LocalDateTime unlockedAt;

    public void setUser(UserProfile user) {
        this.user = user;
    }

    public void setAchievement(Achievements achievement) {
        this.achievement = achievement;
    }

    public void setUnlockedAt(LocalDateTime unlockedAt) {
        this.unlockedAt = unlockedAt;
    }
}
