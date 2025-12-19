package be.kdg.integration3.pawth.presentation.viewmodel.users;

import be.kdg.integration3.pawth.domain.preferences.MeasurementUnits;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class FullUserForm {

    @Size(max = 128, message = "Name cannot be longer than 128 characters")
    private String name;

    @NotBlank(message = "Email is required")
    @Email(message = "Invalid email format")
    @Size(max = 64, message = "Email cannot be longer than 64 characters")
    private String email;

    @Size(max = 128, message = "Bio cannot be longer than 128 characters")
    private String bio;

    private String newPassword;

    private String profilePictureUrl;

    private String timezoneCode;

    private MeasurementUnits units;

    private Boolean remindersEnabled;

    @DateTimeFormat(iso = DateTimeFormat.ISO.TIME)
    private LocalTime reminderTime;

    private Boolean litRoutesPreferred;

    private Integer preferredDailyWalks;
}