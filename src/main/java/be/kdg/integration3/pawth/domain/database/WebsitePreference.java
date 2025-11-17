package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.Theme;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "website_preferences")
@Data
public class WebsitePreference {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private UserProfile user;

    private String font;
    private String color;
    private String background;
    private String language;

     @Enumerated(EnumType.STRING)
     @Column(name="theme")
     private Theme theme;

}
