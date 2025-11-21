package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.StepType;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "step")
@Data
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "leg_id", nullable = false)
    private Leg leg;

    @Column
    private double distance;

    @Enumerated(EnumType.STRING)
    private StepType type;

    @Column(name = "is_lit")
    private Boolean isLit;

    @Column
    private double latitude;

    @Column
    private double longitude;

}
