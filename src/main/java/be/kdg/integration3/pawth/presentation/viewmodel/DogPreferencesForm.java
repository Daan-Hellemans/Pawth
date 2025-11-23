package be.kdg.integration3.pawth.presentation.viewmodel;

import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogPreferencesForm {

    private StepType routeStyle;

    @NotNull(message = "Max distance is required")
    private Integer maxDistance;

    @NotNull(message = "Max duration is required")
    private Integer maxDuration;

    @NotNull
    private Integer weeklyGoal;

    @NotNull
    private GoalType goalType;

}
