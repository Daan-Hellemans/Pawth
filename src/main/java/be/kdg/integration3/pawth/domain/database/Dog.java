package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.BiologicalSex;
import be.kdg.integration3.pawth.domain.database.enums.GoalType;
import be.kdg.integration3.pawth.domain.database.enums.StepType;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "dog_profile")
@Data
public class Dog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column
    private String name;

    @Column(name = "avatar")
    private String avatarUrl;

    @Column
    private String breed;

    @Column
    private Double weight;

    @Enumerated(EnumType.STRING)
    private BiologicalSex sex;

    @Column
    private LocalDateTime birthdate;

    @Embedded
    private DogPreferences preferences;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
