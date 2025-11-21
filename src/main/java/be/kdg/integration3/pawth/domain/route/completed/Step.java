package be.kdg.integration3.pawth.domain.route.completed;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "vw_step")
@Data
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "leg_id", nullable = false)
    private Leg leg;

    @Column(nullable = false)
    private double distance;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "step_type_enum")
    private StepType type;

    @Column(name = "is_lit")
    private Boolean isLit;

    @Column(nullable = false)
    private double latitude;

    @Column(nullable = false)
    private double longitude;

}
