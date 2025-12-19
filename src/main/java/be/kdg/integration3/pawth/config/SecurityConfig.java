package be.kdg.integration3.pawth.config;

import be.kdg.integration3.pawth.service.users.CustomUserDetailsService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.Environment;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CustomUserDetailsService userDetailsService;
    private final Environment environment;

    public SecurityConfig(CustomUserDetailsService userDetailsService, Environment environment) {
        this.userDetailsService = userDetailsService;
        this.environment = environment;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> {
                    /* DEV */
                    if (environment.matchesProfiles("dev")) {
                        auth.anyRequest().permitAll();
                        return;
                    }
                    /* PROD */
                    auth
                            .requestMatchers(
                                    "/",
                                    "/start",
                                    "/team",
                                    "/auth/**",
                                    "/js/**",
                                    "/script/**",
                                    "/style/**",
                                    "/images/**"
                            ).permitAll()
                            .requestMatchers("/admin/**").hasRole("ADMIN")
                            .requestMatchers("/tiers/**").hasRole("ADMIN")
                            .anyRequest().authenticated();
                })

                .exceptionHandling(ex -> ex
                        .accessDeniedHandler((request, response, accessDeniedException) -> {
                            response.sendError(403, "Access Denied");
                        })
                )

                .csrf(csrf -> {
                    /* only DEV! */
                    if (environment.matchesProfiles("dev")) {
                        csrf.disable();
                    }
                })

                .userDetailsService(userDetailsService)

                .formLogin(form -> form
                        .loginPage("/auth/login")
                        .defaultSuccessUrl("/dashboard", true)
                        .permitAll()
                )

                .logout(logout -> logout
                        .logoutUrl("/auth/logout")
                        .logoutSuccessUrl("/auth/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                        .deleteCookies("JSESSIONID")
                        .permitAll()
                )

                .rememberMe(remember -> remember
                        .key("pawth-secret-key")
                        .tokenValiditySeconds(60 * 60 * 24 * 7) // = a week
                        .userDetailsService(userDetailsService)
                );

        return http.build();
    }
}
