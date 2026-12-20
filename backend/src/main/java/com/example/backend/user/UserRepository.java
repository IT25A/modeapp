package com.example.backend.user;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
import java.util.List;

/**
 * Repository für den Datenbankzugriff auf Benutzer.
 * Enthält neben den Standardoperationen eigene Suchmethoden.
 */
public interface UserRepository
        extends JpaRepository<User, Long> {

    /**
     * Sucht einen Benutzer anhand seines Benutzernamens.
     *
     * @param username Gesuchter Benutzername
     * @return Optional mit dem gefundenen Benutzer
     */
    Optional<User> findByUsername(String username);

    /**
     * Sucht einen Benutzer anhand seiner E-Mail-Adresse.
     *
     * @param email Gesuchte E-Mail-Adresse
     * @return Optional mit dem gefundenen Benutzer
     */
    Optional<User> findByEmail(String email);

    /**
     * Sucht bis zu zehn Benutzer mit passendem Benutzernamen.
     * Die Suche ignoriert Groß- und Kleinschreibung.
     *
     * @param username Gesuchter Benutzername oder Teil davon
     * @return Liste der gefundenen Benutzer
     */
    List<User> findTop10ByUsernameContainingIgnoreCase(String username);
}