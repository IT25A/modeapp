package com.example.backend.user;

import com.example.backend.user.dto.RegisterRequest;
import com.example.backend.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Service für die Registrierung neuer Benutzer.
 * Prüft die Verfügbarkeit von Benutzername und E-Mail und speichert den neuen Benutzer.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    /**
     * Erstellt den Service mit den benötigten Abhängigkeiten.
     *
     * @param userRepository Repository für den Datenbankzugriff
     * @param passwordEncoder Zum Verschlüsseln der Passwörter
     */
    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    /**
     * Registriert einen neuen Benutzer.
     *
     * @param request Registrierungsdaten des Benutzers
     * @return Benutzerdaten des neu gespeicherten Benutzers
     */
    public UserResponse register(RegisterRequest request) {

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Email already exists"
            );
        }

        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Username already exists"
            );
        }

        User user = new User();
        user.setUsername(request.username());
        user.setEmail(request.email());

        // Passwort vor dem Speichern verschlüsseln.
        user.setPassword(
            passwordEncoder.encode(request.password())
        );

        User savedUser = userRepository.save(user);

        return new UserResponse(
            savedUser.getId(),
            savedUser.getUsername(),
            savedUser.getEmail()
        );
    }
}