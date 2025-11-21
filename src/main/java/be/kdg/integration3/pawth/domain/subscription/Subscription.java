package be.kdg.integration3.pawth.domain.subscription;

import be.kdg.integration3.pawth.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "subscriptions")
@Data
public class Subscription {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "started_on", nullable = false)
    private LocalDateTime startedOn = LocalDateTime.now();

    @Column(nullable = false)
    private Duration duration;

    @Column(name = "is_paid", nullable = false)
    private boolean isPaid = false;

    @ManyToOne
    @JoinColumn(name = "tier_id", nullable = false)
    private Tier tier;

    @OneToMany(mappedBy = "subscription")
    private List<User> users;

}
