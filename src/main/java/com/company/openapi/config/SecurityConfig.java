package com.company.openapi.config;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.SecurityFilterChain;

import static org.springframework.security.config.Customizer.withDefaults;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Security для DEV режима (form login)
     */
    @Bean
    @ConditionalOnProperty(name = "app.security.type", havingValue = "form", matchIfMissing = true)
    public SecurityFilterChain formLoginSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**", "/error", "/actuator/health").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .anyRequest().authenticated()
                )
                .formLogin(form -> form
                        .loginPage("/login")
                        .defaultSuccessUrl("/specifications", true)
                        .permitAll()
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/login?logout")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                )
                .csrf(withDefaults());

        return http.build();
    }

    /**
     * Security для PROD режима (OAuth2/OIDC)
     */
    @Bean
    @ConditionalOnProperty(name = "app.security.type", havingValue = "oauth2")
    public SecurityFilterChain oauth2SecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/public/**", "/error", "/actuator/health").permitAll()
                        .requestMatchers("/css/**", "/js/**", "/images/**", "/webjars/**").permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .loginPage("/oauth2/authorization/corporate")
                        .defaultSuccessUrl("/specifications", true)
                )
                .logout(logout -> logout
                        .logoutSuccessUrl("/")
                        .invalidateHttpSession(true)
                        .clearAuthentication(true)
                )
                .csrf(withDefaults());

        return http.build();
    }

    /**
     * Тестовые пользователи для DEV режима
     */
    @Bean
    @ConditionalOnProperty(name = "app.security.type", havingValue = "form", matchIfMissing = true)
    public UserDetailsService inMemoryUserDetailsService(PasswordEncoder passwordEncoder) {
        var admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin"))
                .roles("ADMIN", "ARCHITECT", "ANALYST")
                .build();

        var architect = User.builder()
                .username("architect")
                .password(passwordEncoder.encode("architect"))
                .roles("ARCHITECT", "REVIEWER")
                .build();

        var analyst = User.builder()
                .username("analyst")
                .password(passwordEncoder.encode("analyst"))
                .roles("ANALYST")
                .build();

        var reviewer = User.builder()
                .username("reviewer")
                .password(passwordEncoder.encode("reviewer"))
                .roles("REVIEWER")
                .build();

        var developer = User.builder()
                .username("developer")
                .password(passwordEncoder.encode("developer"))
                .roles("VIEWER")
                .build();

        return new InMemoryUserDetailsManager(admin, architect, analyst, reviewer, developer);
    }
}
