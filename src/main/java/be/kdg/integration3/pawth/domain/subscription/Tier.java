package be.kdg.integration3.pawth.domain.subscription;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.util.List;

@Entity
@Immutable
@Table(name = "vw_tier")
@Data
public class Tier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_routes", nullable = false)
    private Integer maxRoutes;

    @Column(name = "max_walks", nullable = false)
    private Integer maxWalks;

    @Column(name = "max_dogs", nullable = false)
    private Integer maxDogs;

    @Column(name = "ads_required", nullable = false)
    private boolean adsRequired;

    @Column(name = "has_badges", nullable = false)
    private boolean hasBadges;

    @Column(name = "has_reminders", nullable = false)
    private boolean hasReminders;

    @Column(name = "has_details", nullable = false)
    private boolean hasDetails;

    @Column(name = "can_customize", nullable = false)
    private boolean canCustomize;

    @Column(name = "sees_weather", nullable = false)
    private boolean seesWeather;

    @Column(name = "is_active", nullable = false)
    private boolean isActive;

    @Column(nullable = false)
    private double price;

    @OneToMany(mappedBy = "tier")
    private List<Subscription> subscriptions;

}
