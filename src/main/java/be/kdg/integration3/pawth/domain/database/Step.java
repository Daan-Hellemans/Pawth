package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "steps")
@Data
public class Step {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    //     @ManyToOne
//     @JoinColumn(name = "lap_id", nullable = false)
//     private Lap lap;

//     @Column(nullable = false)
//     private double distance;

//     @Column(nullable = false)
//     private double latitude;

//     @Column(nullable = false)
//     private double longitude;

}
