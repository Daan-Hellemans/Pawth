package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.Entity;
import org.springframework.data.annotation.Id;

import java.time.LocalTime;

@Entity
public class ReminderSetting {
    @Id
    private Long userId;

    private Boolean enabled;
    private LocalTime reminderTime;
    @jakarta.persistence.Id
    private Long id;

    public Boolean getEnabled() { // <-- Required getter
        return enabled;
    }

    public void setEnabled(Boolean enabled) { // <-- Required setter
        this.enabled = enabled;
    }

    public LocalTime getReminderTime() {
        return reminderTime;
    }

    public void setReminderTime(LocalTime reminderTime) {
        this.reminderTime = reminderTime;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    // ... Add additional getters/setters as needed ...
}
