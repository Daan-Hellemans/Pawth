package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "achievement_badge")
@Data
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon", nullable = false, unique = true)
    private String imageUrl;

    @Column(name = "walks_goal", nullable = false)
    private Integer walksRequired;

    @Column(name = "period_start", nullable = false, unique = true)
    private LocalDate periodStart;

    @OneToMany(mappedBy = "badge", cascade = CascadeType.ALL)
    private List<EarnedBadge> earnedBadges;

}