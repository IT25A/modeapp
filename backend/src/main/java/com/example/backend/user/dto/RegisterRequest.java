
package com.example.backend.user.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * DTO für die Registrierungsdaten eines neuen Benutzers.
 *
 * Enthält die vom Benutzer übermittelten Angaben für die Registrierung:
 * Benutzername, E-Mail-Adresse und Passwort.
 * Stellt mithilfe von Validierungsannotationen sicher, dass alle
 * Pflichtfelder ausgefüllt sind, die E-Mail-Adresse ein gültiges
 * Format besitzt und die vorgegebenen Längenbeschränkungen
 * für Benutzername und Passwort eingehalten werden.
 * 
 */public record RegisterRequest(

    @NotBlank
    @Size(min = 3, max = 50)
    String username,

    @NotBlank
    @Email
    String email,

    @NotBlank
    @Size(min = 8, max = 100)
    String password
) {}
