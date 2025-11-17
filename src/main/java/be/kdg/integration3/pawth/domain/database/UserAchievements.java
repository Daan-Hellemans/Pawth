package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_achievements")
public class UserAchievements {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;  // simple auto-increment ID

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @ManyToOne
    @JoinColumn(name = "achievement_id", nullable = false)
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
