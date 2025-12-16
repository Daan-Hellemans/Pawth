package be.kdg.integration3.pawth.domain.preferences;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalTime;

@Embeddable
@Data
public class UserPreferences {

    @Column(name = "timezone", columnDefinition = "TEXT")
    private String timezoneCode;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "measurement_units_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private MeasurementUnits units = MeasurementUnits.METRIC;

    @Column(name = "reminders_enabled")
    private Boolean remindersEnabled = Boolean.FALSE;

    @Column(name = "reminder_time", columnDefinition = "TIME(0)")
    private LocalTime reminderTime = LocalTime.NOON;

    @Column(name = "lit_routes_preferred")
    private Boolean litRoutesPreferred;

    @Column(name = "walks_per_day")
    private Integer preferredDailyWalks;

    @Transient
    public boolean isApplicable() {
        return Boolean.TRUE.equals(litRoutesPreferred)
                || preferredDailyWalks != null
                || reminderTime != null
                || remindersEnabled != null;
    }

    @Transient
    public boolean isRemindersActive() {
        return Boolean.TRUE.equals(remindersEnabled) && reminderTime != null;
    }

}