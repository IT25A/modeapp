package com.example.backend.user.dto;

/**
 * DTO für die Rückgabe von Benutzerdaten.
 * Enthält die ID, den Benutzernamen und die E-Mail-Adresse eines Benutzers.
 */
public record UserResponse(
    Long id,
    String username,
    String email
) {}