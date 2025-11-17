package be.kdg.integration3.pawth.domain.database;
import be.kdg.integration3.pawth.domain.database.enums.DogSex;
import be.kdg.integration3.pawth.domain.database.enums.GoalType;
import jakarta.persistence.*; import lombok.Data;
import java.time.LocalDateTime;
@Entity
@Table(name = "dog_profiles")
@Data public class DogProfile
{
     @Id
     @GeneratedValue(strategy = GenerationType.IDENTITY)
     private Integer id;

     @Column(name="dog_name")
     private String dog_name;

     @ManyToOne
     @JoinColumn(name = "user_id", nullable = false)
     private UserProfile user;


     @Column(name = "dog_avatar")
     private String dog_avatar;

     @Column(name = "dog_breed")
     private String dog_breed;

     @Column(name = "dog_weight")
     private Double dog_weight;


     @Enumerated(EnumType.STRING)
     @Column(name = "dog_sex", nullable = false, updatable = false)
     private DogSex dog_sex;

      @Column(name = "birth_date")
      private LocalDateTime birth_date;

      @Column(name = "weekly_goal", nullable = false)
      private int weekly_goal;

     @Enumerated(EnumType.STRING)
     @Column(name = "goal_type", nullable = false, updatable=false)
     private GoalType goal_type;
}
