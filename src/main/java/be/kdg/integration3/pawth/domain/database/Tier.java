package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "tiers")
@Data
public class Tier {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

//    @Column(nullable = false, length = 100)
//    private String name;

//    @Column(nullable = false)
//    private double price;
}
