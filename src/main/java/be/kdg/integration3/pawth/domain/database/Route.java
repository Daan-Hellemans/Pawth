package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.RouteCondition;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "routes")
@Data
public class Route {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    @Column(name = "started_at", nullable = false)
    private LocalDateTime startedAt;

    @Column(columnDefinition = "INTERVAL")
    private Duration duration;

    @Column(name = "is_satisfied")
    private Boolean isSatisfied;

    @Enumerated(EnumType.STRING)
    @Column(name = "conditions")
    private RouteCondition conditions;

    public void setConditions(RouteCondition conditions) {
        this.conditions = conditions;
    }
}
