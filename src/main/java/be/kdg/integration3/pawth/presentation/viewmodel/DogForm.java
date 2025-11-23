package be.kdg.integration3.pawth.presentation.viewmodel;

import be.kdg.integration3.pawth.domain.dog.BiologicalSex;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class DogForm {

    @NotBlank
    @Size(max = 32)
    private String name;

    @NotBlank
    private String breed;

    @Past
    private LocalDate birthdate;

    @NotNull
    @Min(1)
    private Double weight;

    @NotNull
    private BiologicalSex sex;

    private String avatarUrl;

}