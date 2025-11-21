package be.kdg.integration3.pawth.domain.database;

import be.kdg.integration3.pawth.domain.database.enums.WebsiteTheme;
import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "website_preferences")
@Data
public class WebsitePreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column
    private String font;

    @Column
    private String color;

    @Column
    private String background;

    @Column
    private String language;

    @Enumerated(EnumType.STRING)
    private WebsiteTheme theme;

}
