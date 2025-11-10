package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.DogSex;
import be.kdg.integration3.pawth.domain.database.enums.GoalType;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Entity
@Table(name = "dog_profiles")
@Data
public class DogProfile {
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Integer id;

//     @ManyToOne
//     @JoinColumn(name = "user_id", nullable = false)
//     private UserProfile user;

//     @Column(name = "dog_name", nullable = false)
//     private String dogName;

//     @Column(name = "dog_avatar")
//     private String dogAvatar;

//     @Column(name = "dog_breed")
//     private String dogBreed;

//     @Column(name = "dog_weight")
//     private Double dogWeight;

//     @Enumerated(EnumType.STRING)
//     @Column(name = "dog_sex")
//     private DogSex dogSex;

//     @Column(name = "birth_date")
//     private LocalDateTime birthDate;

//     @Column(name = "weekly_goal", nullable = false)
//     private int weeklyGoal;

//     @Enumerated(EnumType.STRING)
//     @Column(name = "goal_type", nullable = false)
//     private GoalType goalType;

}
