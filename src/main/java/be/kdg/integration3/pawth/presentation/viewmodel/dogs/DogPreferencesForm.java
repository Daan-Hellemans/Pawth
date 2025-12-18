package be.kdg.integration3.pawth.presentation.viewmodel.dogs;

import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import jakarta.validation.constraints.Max;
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

    @Min(value = 0, message = "Distance cannot be less than 0 m")
    @Max(value = 141_600, message = "Distance cannot be more than 141600 m")
    private Integer maxDistance;

    @Min(value = 0, message = "Duration cannot be less than 0 min")
    @Max(value = 1440, message = "Duration cannot be more than 24 h")
    private Integer maxDuration;

    @NotNull(message = "You need to choose a weekly goal")
    @Min(value = 0, message = "Cannot be less than 0")
    @Max(value = 991_200, message = "Cannot be more than 991200")
    private Integer weeklyGoal = 61_950;

    @NotNull(message = "You need to provide a goal type")
    private GoalType goalType = GoalType.METERS;

}
