package be.kdg.integration3.pawth.presentation.viewmodel.route;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import lombok.Data;

@Data
public abstract class RouteForm {

    @DecimalMin("-90.0")
    @DecimalMax("90.0")
    private double startLatitude;

    @DecimalMin("-180.0")
    @DecimalMax("180.0")
    private double startLongitude;

}