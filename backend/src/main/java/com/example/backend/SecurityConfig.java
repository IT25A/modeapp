package com.example.backend;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Konfiguriert die Sicherheitseinstellungen der Anwendung.
 * Legt fest, welche Endpunkte öffentlich erreichbar sind und welche
 * eine Authentifizierung erfordern.
 */
@Configuration
public class SecurityConfig {

    /**
     * Stellt einen BCrypt-Encoder zum sicheren Hashen von Passwörtern bereit.
     *
     * @return PasswordEncoder für die Passwortverschlüsselung
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    /**
     * Konfiguriert die HTTP-Sicherheitsregeln und die Basic-Authentifizierung.
     *
     * @param http HTTP-Sicherheitskonfiguration von Spring Security
     * @return konfigurierte Sicherheitsfilterkette
     * @throws Exception bei einem Fehler während der Konfiguration
     */
    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        http
            .csrf(csrf -> csrf.disable())
            .authorizeHttpRequests(auth -> auth
                .requestMatchers("/api/auth/register").permitAll()
                .anyRequest().authenticated()
            )
            .httpBasic(Customizer.withDefaults());

        return http.build();
    }
}