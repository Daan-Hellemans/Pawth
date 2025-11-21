package be.kdg.integration3.pawth.domain.user;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.preferences.WebsitePreferences;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user_profile")
@Data
public class User {

    /* ATTRIBUTES */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false, unique = true, length = 100)
    private String username;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(name = "password", nullable = false, length = 60)
    private String passwordHash;

    @Column(name = "profile_picture")
    private String profilePictureUrl = "/images/placeholder_user.jpg";

    @Column
    private String name;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "created_on", nullable = false, updatable = false)
    private LocalDateTime createdOn = LocalDateTime.now();

    @Column(name = "is_active")
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", nullable = false)
    private UserType userType = UserType.NORMAL;

    /* SUB-DIVISIONS */

    @Embedded
    private UserPreferences preferences;

    /* RELATIONS */

    @OneToMany(mappedBy = "user")
    private List<Dog> dogs;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<WalkedRoute> routes;

    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL)
    private List<Reminder> reminders;

    @OneToMany(mappedBy = "user")
    private List<EarnedBadge> badges;

    @OneToOne(mappedBy = "user", cascade = CascadeType.ALL)
    private WebsitePreferences websitePreferences;

    @OneToOne(mappedBy = "registeredUser")
    private WeatherStation weatherStation;

    @ManyToOne
    @JoinColumn(name = "subscription_id")
    private Subscription subscription;

}
