package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.RouteCondition;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Entity
@Table(name = "routes")
@Data
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column
    private Long duration;

    @Column(name = "is_satisfied")
    private Boolean isSatisfied;

    @Enumerated(EnumType.STRING)
    @Column(name = "conditions")
    private RouteCondition conditions;

    public String getFormattedDuration() {
        if (duration == null) return "00:00:00";
        long totalSeconds = duration;
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public String getFormattedDate() {
        if (startedAt == null) return "";
        return startedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
    }

    public void setDuration(Long duration) {
        this.duration = duration;
    }
}
