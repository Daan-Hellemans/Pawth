package be.kdg.integration3.pawth.presentation.viewmodel;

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

    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    @PastOrPresent(message = "Birthdate must be before today")
    private LocalDate birthdate;

    @DecimalMin(value = "0.1", message = "Weight cannot be less than 100 grams")
    private Double weight;

    private BiologicalSex sex;

    private String avatarUrl;

    private StepType routeStyle;

    @Min(0)
    private Integer maxDistance;

    @Min(0)
    private Integer maxDuration;

    @NotNull(message = "You need to choose a weekly goal")
    private Integer weeklyGoal = 61950;

    @NotNull(message = "You need to provide a goal type")
    private GoalType goalType = GoalType.METERS;

    @Override
    public String toString() {
        return birthdate != null ? birthdate.getClass().getName() : "null";
    }

}