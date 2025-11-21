package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "earned_badge")
@Data
public class EarnedBadge {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne
    @JoinColumn(name = "badge_id", nullable = false)
    private Achievement badge;

}