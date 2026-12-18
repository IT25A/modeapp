
package com.example.backend.user;

import com.example.backend.user.dto.RegisterRequest;
import com.example.backend.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST-Controller für die Benutzerregistrierung.
 *
 * Stellt den HTTP-Endpunkt zur Registrierung neuer Benutzer bereit.
 * Nimmt die Registrierungsdaten als Request entgegen, validiert
 * diese und leitet sie an den AuthService zur Verarbeitung weiter.
 * Gibt nach erfolgreicher Registrierung die Benutzerdaten als
 * UserResponse zurück.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
        @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }
}
