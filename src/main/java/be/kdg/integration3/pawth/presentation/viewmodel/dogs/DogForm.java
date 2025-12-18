package be.kdg.integration3.pawth.presentation.viewmodel.dogs;

import be.kdg.integration3.pawth.domain.dog.BiologicalSex;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogForm {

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

}