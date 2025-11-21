package be.kdg.integration3.pawth.domain.record;

import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalDateTime;

@Entity
@Table(name = "vw_activity_record")
@Data
public class ActivityRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "users_amount", nullable = false)
    private Integer usersAmount;

    @Column(name = "captured_on", nullable = false, columnDefinition = "TIMESTAMP(0)")
    private LocalDateTime capturedOn = LocalDateTime.now();

}