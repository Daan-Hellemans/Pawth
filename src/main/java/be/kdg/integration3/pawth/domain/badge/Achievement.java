package be.kdg.integration3.pawth.domain.badge;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.View;

import java.time.YearMonth;
import java.util.List;

@Entity
@Immutable
@Table(name = "vw_achievement_badge")
@Data
public class Achievement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "icon", nullable = false, unique = true, length = 32)
    private String imageUrl;

    @Column(name = "walks_goal", nullable = false)
    private Integer walksRequired;

    @Column(name = "period", nullable = false, unique = true, length = 8)
    private YearMonth period;

    @OneToMany(mappedBy = "badge", cascade = CascadeType.ALL)
    private List<EarnedBadge> earnedBadges;

}