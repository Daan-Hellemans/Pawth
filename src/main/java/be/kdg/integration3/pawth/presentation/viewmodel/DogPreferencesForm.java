package be.kdg.integration3.pawth.presentation.viewmodel;

import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogPreferencesForm {

    private StepType routeStyle;

    @Min(0)
    private Integer maxDistance;

    @Min(0)
    private Integer maxDuration;

    @NotNull(message = "You need to choose a weekly goal")
    private Integer weeklyGoal = 61950;

    @NotNull(message = "You need to provide a goal type")
    private GoalType goalType = GoalType.METERS;

}
