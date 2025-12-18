package be.kdg.integration3.pawth.presentation.viewmodel;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.DecimalMax;
import lombok.*;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor

public class ActivationForm {
    @NotBlank
    @Pattern(regexp = "^[A-Z0-9]{5}-[A-Z0-9]{5}$", message = "Invalid format")
    private String activationCode;

    @NotNull(message = "Latitude is required")
    @DecimalMin(value = "51.13870", message = "Must be between 51.13870 and 51.38120")
    @DecimalMax(value = "51.38120", message = "Must be between 51.13870 and 51.38120")
    private Double latitude;

    @NotNull(message = "Longitude is required")
    @DecimalMin(value = "4.18800", message = "Must be between 4.18800 and 4.52400")
    @DecimalMax(value = "4.52400", message = "Must be between 4.18800 and 4.52400")
    private Double longitude;
}
