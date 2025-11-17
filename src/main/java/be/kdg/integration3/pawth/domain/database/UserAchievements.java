package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "user_achievements")
public class UserAchievements {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Setter
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Setter
    @ManyToOne
    @JoinColumn(name = "achievement_id", nullable = false)
    private Achievements achievement;

    @Setter
    @Column(name = "unlocked_at", nullable = false)
    private LocalDateTime unlockedAt;

}
