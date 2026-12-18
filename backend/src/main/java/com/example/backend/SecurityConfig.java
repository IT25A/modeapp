
package com.example.backend;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
/**
 * Konfigurationsklasse für die Sicherheitseinstellungen der Anwendung.
 *
 * Legt fest, wie eingehende HTTP-Anfragen abgesichert werden.
 * Konfiguriert die Authentifizierung über HTTP Basic und bestimmt,
 * welche Endpunkte öffentlich zugänglich sind und welche eine
 * Authentifizierung erfordern.
 * Stellt außerdem einen BCryptPasswordEncoder bereit, um Passwörter
 * sicher zu verschlüsseln bzw. zu hashen.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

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
