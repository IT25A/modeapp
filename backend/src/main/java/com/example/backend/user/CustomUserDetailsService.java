package com.example.backend.user;

import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

/**
 * Stellt Benutzerdaten für die Authentifizierung durch Spring Security bereit.
 * Sucht Benutzer anhand ihrer E-Mail-Adresse in der Datenbank.
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    /**
     * Erstellt den Service mit dem benötigten Repository.
     *
     * @param userRepository Repository für den Datenbankzugriff
     */
    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    /**
     * Lädt einen Benutzer anhand seiner E-Mail-Adresse.
     *
     * @param email E-Mail-Adresse des Benutzers
     * @return Anmeldedaten des Benutzers inklusive seiner Rolle
     * @throws UsernameNotFoundException wenn kein Benutzer gefunden wurde
     */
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