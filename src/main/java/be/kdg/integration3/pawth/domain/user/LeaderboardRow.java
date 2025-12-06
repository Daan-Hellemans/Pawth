package be.kdg.integration3.pawth.domain.user;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "vw_leaderboard")
public class LeaderboardRow {

    @Id
    private Long userId;

    private int points;
    private long totalWalks;
    private int weeklyWalks;
    private long badgeCount;
    private long dogCount;
    private boolean isActive;
    private String tierName;
    private String name;
    private String profilePicture;

}