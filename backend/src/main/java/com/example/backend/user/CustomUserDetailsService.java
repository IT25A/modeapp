
package com.example.backend.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Service zur Bereitstellung von Benutzerdaten für Spring Security.
 *
 * Sucht einen User anhand seiner E-Mail-Adresse in der Datenbank
 * und stellt dessen Anmeldedaten für den Authentifizierungsprozess
 * bereit. Dabei werden die E-Mail-Adresse und das gespeicherte
 * Passwort übergeben sowie die Rolle USER zugewiesen.
 * Wird kein passender User gefunden, wird eine
 * UsernameNotFoundException ausgelöst.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
            .orElseThrow(() -> new UsernameNotFoundException(
                "User not found: " + email
            ));

        return org.springframework.security.core.userdetails.User
            .withUsername(user.getEmail())
            .password(user.getPassword())
            .roles("USER")
            .build();
    }
}
