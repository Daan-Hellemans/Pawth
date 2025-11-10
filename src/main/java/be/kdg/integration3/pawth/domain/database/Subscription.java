package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

import java.time.Duration;
import java.time.LocalDateTime;

@Entity
@Table(name = "subscriptions")
@Data
public class Subscription {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

//     @Column(name = "started_on", nullable = false)
//     private LocalDateTime startedOn = LocalDateTime.now();

//     @Column(nullable = false, columnDefinition = "INTERVAL")
//     private Duration duration;

//     @Column(name = "is_paid", nullable = false)
//     private boolean isPaid;

//     @ManyToOne
//     @JoinColumn(name = "tier_id", nullable = false)
//     private Tier tier;

}
