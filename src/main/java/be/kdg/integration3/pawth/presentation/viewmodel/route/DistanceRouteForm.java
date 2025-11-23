package be.kdg.integration3.pawth.presentation.viewmodel.route;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Data
@AllArgsConstructor
@NoArgsConstructor
public class DistanceRouteForm extends RouteForm {

    @DecimalMin("0.0")
    private double distanceAmount;

    @NotNull
    @Pattern(regexp = "^(m|km)$")
    private String distanceUnit;

}