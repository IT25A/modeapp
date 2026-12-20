package com.example.backend.user;

import com.example.backend.user.dto.RegisterRequest;
import com.example.backend.user.dto.UserResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

/**
 * REST-Controller für die Benutzerregistrierung.
 * Nimmt Registrierungsanfragen entgegen und leitet sie an den AuthService weiter.
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;

    /**
     * Erstellt den Controller mit dem benötigten AuthService.
     *
     * @param authService Service für die Benutzerregistrierung
     */
    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    /**
     * Registriert einen neuen Benutzer.
     *
     * @param request Validierte Registrierungsdaten
     * @return Benutzerdaten des neu erstellten Benutzers
     */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public UserResponse register(
        @Valid @RequestBody RegisterRequest request
    ) {
        return authService.register(request);
    }
}