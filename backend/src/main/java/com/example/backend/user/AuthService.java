
package com.example.backend.user;

import com.example.backend.user.dto.RegisterRequest;
import com.example.backend.user.dto.UserResponse;
import org.springframework.http.HttpStatus;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

/**
 * Service-Klasse für die Registrierung neuer Benutzer.
 *
 * Übernimmt die Geschäftslogik des Registrierungsprozesses.
 * Prüft, ob die angegebene E-Mail-Adresse oder der Benutzername
 * bereits vergeben ist, und verhindert dadurch doppelte Accounts.
 * Verschlüsselt das Passwort mithilfe des PasswordEncoders,
 * bevor der User in der Datenbank gespeichert wird.
 * Gibt anschließend die Benutzerdaten als UserResponse zurück.
 */
@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
        UserRepository userRepository,
        PasswordEncoder passwordEncoder
    ) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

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

        // Niemals das Klartextpasswort speichern!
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
