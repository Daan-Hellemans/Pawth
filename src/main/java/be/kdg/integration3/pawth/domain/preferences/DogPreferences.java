package be.kdg.integration3.pawth.domain.preferences;

import be.kdg.integration3.pawth.domain.route.completed.StepType;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Duration;

@Embeddable
@Data
public class DogPreferences {

    @Enumerated(EnumType.STRING)
    @Column(name = "route_style", columnDefinition = "step_type_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private StepType routeStyle;

    @Column(name = "max_distance")
    private Integer maxDistance;

    @Column(name = "max_duration")
    private Duration maxDuration;

    @Column(name = "weekly_goal", nullable = false)
    private int weeklyGoal = 61950;

    @Enumerated(EnumType.STRING)
    @Column(name = "goal_type", nullable = false, columnDefinition = "goal_type_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private GoalType goalType = GoalType.METERS;

    @Transient
    public boolean isAppliable() {
        return (routeStyle != null)
                || maxDistance != null
                || maxDuration != null
                || weeklyGoal > 0;
    }

}