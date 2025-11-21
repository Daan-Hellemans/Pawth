package be.kdg.integration3.pawth.domain.reminder;

import be.kdg.integration3.pawth.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;

import java.time.LocalTime;

@Entity
@Table(name = "reminder")
@Data
public class Reminder {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private String heading;

    @Column(columnDefinition = "TEXT")
    private String content;

    @Column(name = "is_sent", nullable = false)
    private Boolean isSent = false;

    @Column(name = "timestamp", nullable = false)
    private LocalTime reminderTime;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

}
