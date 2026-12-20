package com.example.backend.friend.dto;

import com.example.backend.friend.FriendshipStatus;

import java.time.LocalDateTime;

/**
 * DTO für die Rückgabe einer Freundschaft.
 * Enthält die beteiligten Benutzer, den Status und den Erstellungszeitpunkt.
 */
public record FriendshipResponse(
    Long id,
    FriendUserResponse requester,
    FriendUserResponse receiver,
    FriendshipStatus status,
    LocalDateTime createdAt
) {}