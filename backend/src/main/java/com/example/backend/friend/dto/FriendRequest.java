package com.example.backend.friend.dto;

import jakarta.validation.constraints.NotNull;

/**
 * DTO für eine Freundschaftsanfrage.
 * Enthält die ID des Benutzers, an den die Anfrage gesendet wird.
 */
public record FriendRequest(
    @NotNull
    Long receiverId
) {}