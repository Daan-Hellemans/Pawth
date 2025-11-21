package be.kdg.integration3.pawth.domain.subscription;

import jakarta.persistence.*;
import lombok.Data;

import java.util.List;

@Entity
@Table(name = "tiers")
@Data
public class Tier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "max_routes", nullable = false)
    private Integer maxRoutes;

    @Column(name = "max_walks", nullable = false)
    private Integer maxWalks;

    @Column(name = "max_dogs", nullable = false)
    private Integer maxDogs;

    @Column(name = "ads_required")
    private boolean adsRequired;

    @Column(name = "has_badges")
    private boolean hasBadges;

    @Column(name = "has_reminders")
    private boolean hasReminders;

    @Column(name = "has_details")
    private boolean hasDetails;

    @Column(name = "can_customize")
    private boolean canCustomize;

    @Column(name = "sees_weather")
    private boolean seesWeather;

    @Column(name = "is_active")
    private boolean isActive;

    @Column
    private double price;

    @OneToMany(mappedBy = "tier")
    private List<Subscription> subscriptions;

}
