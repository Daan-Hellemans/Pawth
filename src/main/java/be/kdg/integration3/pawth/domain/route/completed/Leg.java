package be.kdg.integration3.pawth.domain.route.completed;

import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.util.List;

@Entity
@Immutable
@Table(name = "vw_leg")
@Data
public class Leg {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "route_id", nullable = false)
    private WalkedRoute route;

    @OneToMany(mappedBy = "leg", cascade = CascadeType.ALL)
    private List<Step> steps;

}
