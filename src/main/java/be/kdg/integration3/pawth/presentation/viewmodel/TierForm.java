package be.kdg.integration3.pawth.presentation.viewmodel;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TierForm {

    @NotBlank(message = "Name is required")
    @Size(max = 32, message = "Name cannot be longer than 32 characters")
    private String name;

    @Size(max = 1000, message = "Description cannot be longer than 1000 characters")
    private String description;

    @NotNull(message = "Price is required")
    @DecimalMin(value = "0.0", message = "Price cannot be negative")
    private Double price;

    private boolean isActive = true;

    private boolean adsRequired = false;

    private boolean canCustomize = false;

    private boolean seesWeather = false;

    private boolean hasBadges = false;

    private boolean hasDetails = false;

    private boolean hasReminders = false;

    @NotNull(message = "Maximum dogs is required")
    @Min(value = 1, message = "Maximum dogs must be at least 1")
    private Integer maxDogs;

    @NotNull(message = "Maximum routes is required")
    @Min(value = 0, message = "Maximum routes cannot be negative")
    private Integer maxRoutes;

    @NotNull(message = "Maximum walks is required")
    @Min(value = 0, message = "Maximum walks cannot be negative")
    private Integer maxWalks;

}
