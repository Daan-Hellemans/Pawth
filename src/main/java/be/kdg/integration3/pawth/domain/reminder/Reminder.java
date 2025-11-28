package be.kdg.integration3.pawth.domain.reminder;

import be.kdg.integration3.pawth.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

import java.time.LocalTime;

@Entity
@Immutable
@Table(name = "vw_reminder")
@Data
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 64)
    private String heading;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_sent", nullable = false)
    private Boolean isSent = false;

    @Column(name = "timestamp", nullable = false, columnDefinition = "TIME(0)")
    private LocalTime reminderTime;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
