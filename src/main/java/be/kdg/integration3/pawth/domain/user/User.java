package be.kdg.integration3.pawth.domain.user;

import be.kdg.integration3.pawth.domain.reminder.Reminder;
import be.kdg.integration3.pawth.domain.dog.Dog;
import be.kdg.integration3.pawth.domain.subscription.Subscription;
import be.kdg.integration3.pawth.domain.badge.EarnedBadge;
import be.kdg.integration3.pawth.domain.preferences.UserPreferences;
import be.kdg.integration3.pawth.domain.preferences.WebsitePreferences;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.weather.WeatherStation;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "vw_user_profile")
@Data
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    /* ATTRIBUTES */

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String username;

    @Column(nullable = false, unique = true, length = 64)
    private String email;

    @Column(name = "password", nullable = false, length = 60)
    @JdbcTypeCode(SqlTypes.CHAR)
    private String passwordHash;

    @Column(name = "profile_picture", length = 32)
    private String profilePictureUrl = "/images/placeholder_user.jpg";

    @Column(nullable = false, length = 128)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String bio;

    @Column(name = "created_on", nullable = false, updatable = false, columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime createdOn = LocalDateTime.now();

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "user_type", columnDefinition = "user_type_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private UserType userType = UserType.NORMAL;

    /* SUB-DIVISIONS */

    @Embedded
    private UserPreferences preferences;

    /* RELATIONS */

    @OneToMany(mappedBy = "user")
    @JsonManagedReference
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
