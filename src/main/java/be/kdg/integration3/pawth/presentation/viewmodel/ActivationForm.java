package be.kdg.integration3.pawth.presentation.viewmodel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ActivationForm {
    @NotBlank
    @Pattern(regexp = "^[A-Z0-9]{5}-[A-Z0-9]{5}$", message = "Invalid format")
    private String activationCode;
}
