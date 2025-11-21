package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.MeasurementUnits;
import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import lombok.Data;

import java.time.LocalTime;

@Embeddable
@Data
public class UserPreferences {

    @Column(name = "timezone", columnDefinition = "TEXT")
    private String timezoneCode;

    @Enumerated(EnumType.STRING)
    private MeasurementUnits units = MeasurementUnits.METRIC;

    @Column(name = "reminders_enabled")
    private Boolean remindersEnabled;

    @Column(name = "reminder_time")
    private LocalTime reminderTime = LocalTime.NOON;

    @Column(name = "lit_routes_preferred")
    private Boolean litRoutesPreferred;

    @Column(name = "walks_per_day")
    private Integer preferredDailyWalks;

}