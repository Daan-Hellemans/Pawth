package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "laps")
@Data
public class Lap {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

//    @ManyToOne
//    @JoinColumn(name = "route_id", nullable = false)
//    private Route route;
}
