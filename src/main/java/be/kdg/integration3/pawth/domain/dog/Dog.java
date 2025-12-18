package be.kdg.integration3.pawth.domain.dog;

import be.kdg.integration3.pawth.domain.preferences.DogPreferences;
import be.kdg.integration3.pawth.domain.route.completed.WalkedRoute;
import be.kdg.integration3.pawth.domain.user.User;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.time.LocalDate;
import java.util.List;

@Entity
@Table(name = "vw_dog_profile")
@Data
public class Dog {

    public static final String DEFAULT_AVATAR_URL = "dogs/presets/paw.jpg";

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(length = 32)
    private String name;

    @Column(name = "avatar", length = 32)
    private String avatarUrl = DEFAULT_AVATAR_URL;

    @Column(length = 32)
    private String breed;

    @Column
    private Double weight;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "biological_sex_enum")
    @JdbcTypeCode(SqlTypes.NAMED_ENUM)
    private BiologicalSex sex;

    @Column
    private LocalDate birthdate;

    @Embedded
    private DogPreferences preferences;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private User user;

    @ManyToMany(mappedBy = "dogs")
    private List<WalkedRoute> walkedRoutes;

}
