package be.kdg.integration3.pawth.domain.route.completed;

import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.user.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.Size;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Entity
@Immutable
@Table(name = "vw_walked_route")
@Data
public class WalkedRoute {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "started_at", nullable = false, columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime startedAt;

    @Column(nullable = false)
    private Duration duration;

    @Column(columnDefinition = "TEXT")
    private String note;

    @Column(name = "is_satisfied")
    private Boolean isSatisfied;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "route_conditions_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private RouteConditions conditions;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

    @OneToMany(mappedBy = "route", cascade = CascadeType.ALL)
    @Size(min = 2, max = 2)
    private List<Leg> legs;

    @ManyToMany
    @JoinTable(name = "walked_dogs", joinColumns = @JoinColumn(name = "walk_id"), inverseJoinColumns = @JoinColumn(name = "dog_id"))
    private List<Dog> dogs;

    public String getFormattedDuration() {
        if (duration == null) return "00:00:00";
        long totalSeconds = duration.getSeconds();
        long hours = totalSeconds / 3600;
        long minutes = (totalSeconds % 3600) / 60;
        long seconds = totalSeconds % 60;
        return String.format("%02d:%02d:%02d", hours, minutes, seconds);
    }

    public String getFormattedDate() {
        if (startedAt == null) return "";
        return startedAt.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
    }

    public void setDuration(Duration duration) {
        this.duration = duration;
    }
}
