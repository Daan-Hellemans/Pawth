package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.GoalType;
import be.kdg.integration3.pawth.domain.database.enums.StepType;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.time.Duration;

@Embeddable
@Data
public class DogPreferences {

    @Enumerated(EnumType.STRING)
    @Column(name = "route_style")
    private StepType routeStyle;

    @Column(name = "max_distance")
    private Integer maxDistance;

    @Column(name = "max_duration")
    private Duration maxDuration;

    @Column(name = "weekly_goal")
    private int weeklyGoal;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false)
    private GoalType goalType;

}