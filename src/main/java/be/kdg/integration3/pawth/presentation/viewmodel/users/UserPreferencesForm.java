package be.kdg.integration3.pawth.presentation.viewmodel.users;

import be.kdg.integration3.pawth.domain.preferences.MeasurementUnits;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import jakarta.validation.constraints.*;
import lombok.Data;
import org.springframework.format.annotation.DateTimeFormat;
import java.time.LocalTime;

@Data
public class UserPreferencesForm {

    @NotNull
    private MeasurementUnits units;

    private Boolean remindersEnabled;

    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime reminderTime;

    private Boolean litRoutesPreferred;

    @Min(1) @Max(10)
    private Integer preferredDailyWalks;

    public void loadFromEntity(UserPreferences prefs) {
        this.units = prefs.getUnits();
        this.remindersEnabled = prefs.getRemindersEnabled();
        this.reminderTime = prefs.getReminderTime();
        this.litRoutesPreferred = prefs.getLitRoutesPreferred();
        this.preferredDailyWalks = prefs.getPreferredDailyWalks();
    }

    public UserPreferences toEntity() {
        UserPreferences prefs = new UserPreferences();
        prefs.setUnits(this.units);
        prefs.setRemindersEnabled(this.remindersEnabled);
        prefs.setReminderTime(this.reminderTime);
        prefs.setLitRoutesPreferred(this.litRoutesPreferred);
        prefs.setPreferredDailyWalks(this.preferredDailyWalks);
        return prefs;
    }
}
