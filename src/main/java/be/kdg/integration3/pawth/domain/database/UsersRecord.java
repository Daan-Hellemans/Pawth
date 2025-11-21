package be.kdg.integration3.pawth.domain.database;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "users_record")
@Data
public class UsersRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(name = "users_amount", nullable = false)
    private Integer usersAmount;

    @Column(name = "captured_on", nullable = false)
    private LocalDateTime capturedOn = LocalDateTime.now();
}