package be.kdg.integration3.pawth.domain.preferences;

import be.kdg.integration3.pawth.domain.user.User;
import jakarta.persistence.*;
import lombok.Data;
import org.hibernate.annotations.Immutable;

@Entity
@Immutable
@Table(name = "vw_website_preferences")
@Data
public class WebsitePreferences {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @OneToOne
    @JoinColumn(name = "user_id", unique = true)
    private User user;

    @Column(length = 96)
    private String font;

    @Column(length = 64)
    private String color;

    @Column(length = 64)
    private String background;

    @Column(length = 5)
    private String language;

    @Enumerated(EnumType.STRING)
    @Column(columnDefinition = "website_theme_enum")
    private WebsiteTheme theme;

}
