package be.kdg.integration3.pawth.presentation.viewmodel.dogs;

import be.kdg.integration3.pawth.domain.dog.BiologicalSex;
import be.kdg.integration3.pawth.domain.preferences.GoalType;
import be.kdg.integration3.pawth.domain.route.completed.StepType;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FullDogForm {

    @NotBlank(message = "Name is required")
    @Size(max = 32, message = "Name cannot be longer than 32 characters")
    private String name;

    @Size(max = 32, message = "Breed cannot be longer than 32 characters")
    private String breed;

    @PastOrPresent(message = "Birthdate must be before today")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate birthdate;

    @DecimalMin(value = "0.1", message = "Weight cannot be less than 100 grams")
    @DecimalMax(value = "300", message = "Weight cannot be more than 300 kg")
    private Double weight;

    private BiologicalSex sex;

    private String avatarUrl;

    private StepType routeStyle;

    @Min(value = 0, message = "Distance cannot be less than 0 m")
    @Max(value = 141_600, message = "Distance cannot be more than 141600 m")
    private Integer maxDistance;

    @Min(value = 0, message = "Duration cannot be less than 0 min")
    @Max(value = 1_440, message = "Duration cannot be more than 24 h")
    private Integer maxDuration;

    @NotNull(message = "You need to choose a weekly goal")
    @Min(value = 0, message = "Cannot be less than 0")
    @Max(value = 991_200, message = "Cannot be more than 991200")
    private Integer weeklyGoal = 61_950;

    @NotNull(message = "You need to provide a goal type")
    private GoalType goalType = GoalType.METERS;

    @Override
    public String toString() {
        return birthdate != null ? birthdate.getClass().getName() : "null";
    }

}